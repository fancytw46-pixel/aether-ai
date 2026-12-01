package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiModelOption
import com.example.model.AiPersona
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun conversationsCollection(userId: String) =
        db.collection("users").document(userId).collection("conversations")

    private fun messagesCollection(userId: String, conversationId: String) =
        conversationsCollection(userId).document(conversationId).collection("messages")

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/conversations"
        emitAll(
            conversationsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Conversation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<Conversation> { it.pinned }
                            .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> = flow {
        require(userId.isNotBlank() && conversationId.isNotBlank()) {
            "User ID and Conversation ID must not be blank."
        }
        val path = "users/$userId/conversations/$conversationId/messages"
        emitAll(
            messagesCollection(userId, conversationId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createConversationWithFirstMessage(
        userId: String,
        title: String,
        persona: AiPersona,
        modelOption: AiModelOption,
        firstMessageText: String,
        hasImageAttachment: Boolean
    ): Result<Pair<String, String>> {
        val path = "users/$userId/conversations"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeText = firstMessageText.trim().take(32000)
            require(safeText.isNotEmpty() || hasImageAttachment) { "Message cannot be empty." }
            val safeTitle = title.trim().ifBlank { "New Chat" }.take(120)
            val previewSource = safeText.ifBlank { "Image attached" }
            val safePreview = previewSource.replace("\n", " ").take(300)

            val convRef = conversationsCollection(uid).document()
            val msgRef = convRef.collection("messages").document()

            val convPayload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "personaId" to persona.id,
                "modelId" to modelOption.modelId,
                "lastMessagePreview" to safePreview,
                "pinned" to false,
                "messageCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val msgPayload = mapOf(
                "userId" to uid,
                "role" to ChatMessage.ROLE_USER,
                "text" to safeText,
                "hasImageAttachment" to hasImageAttachment,
                "modelId" to "",
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.runBatch { batch ->
                batch.set(convRef, convPayload)
                batch.set(msgRef, msgPayload)
            }.await()

            Result.success(convRef.id to msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun appendMessage(
        userId: String,
        conversationId: String,
        role: String,
        text: String,
        hasImageAttachment: Boolean,
        modelId: String
    ): Result<String> {
        val path = "users/$userId/conversations/$conversationId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(conversationId.isNotBlank()) { "Conversation ID must not be blank." }
            val safeText = text.trim().take(32000)
            require(safeText.isNotEmpty() || hasImageAttachment) { "Message cannot be empty." }
            require(role == ChatMessage.ROLE_USER || role == ChatMessage.ROLE_MODEL) {
                "Invalid role."
            }

            val convRef = conversationsCollection(uid).document(conversationId)
            val msgRef = convRef.collection("messages").document()
            val safePreview = safeText.ifBlank { "Image attached" }.replace("\n", " ").take(300)

            val msgPayload = mapOf(
                "userId" to uid,
                "role" to role,
                "text" to safeText,
                "hasImageAttachment" to hasImageAttachment,
                "modelId" to modelId.take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.runBatch { batch ->
                batch.set(msgRef, msgPayload)
                batch.update(
                    convRef,
                    mapOf(
                        "lastMessagePreview" to safePreview,
                        "messageCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateConversationTitle(
        userId: String,
        conversationId: String,
        newTitle: String
    ): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = newTitle.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Title cannot be empty." }
            conversationsCollection(uid).document(conversationId)
                .update(
                    mapOf(
                        "title" to safeTitle,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePinConversation(
        userId: String,
        conversationId: String,
        pinned: Boolean
    ): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            conversationsCollection(uid).document(conversationId)
                .update(
                    mapOf(
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateConversationConfig(
        userId: String,
        conversationId: String,
        persona: AiPersona,
        modelOption: AiModelOption
    ): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            conversationsCollection(uid).document(conversationId)
                .update(
                    mapOf(
                        "personaId" to persona.id,
                        "modelId" to modelOption.modelId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMessageText(
        userId: String,
        conversationId: String,
        messageId: String,
        newText: String,
        modelId: String
    ): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId/messages/$messageId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeText = newText.trim().take(32000)
            require(safeText.isNotEmpty()) { "Message text cannot be empty." }
            messagesCollection(uid, conversationId).document(messageId)
                .update(
                    mapOf(
                        "text" to safeText,
                        "modelId" to modelId.take(60)
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessagesAndRefreshSummary(
        userId: String,
        conversationId: String,
        messageIdsToDelete: List<String>,
        newLastPreview: String,
        newMessageCount: Long
    ): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val convRef = conversationsCollection(uid).document(conversationId)
            db.runBatch { batch ->
                messageIdsToDelete.forEach { msgId ->
                    batch.delete(convRef.collection("messages").document(msgId))
                }
                batch.update(
                    convRef,
                    mapOf(
                        "lastMessagePreview" to newLastPreview.take(300),
                        "messageCount" to newMessageCount.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit> {
        val path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val convRef = conversationsCollection(uid).document(conversationId)
            val messagesSnap = convRef.collection("messages").get().await()
            val docs = messagesSnap.documents
            docs.chunked(400).forEach { chunk ->
                db.runBatch { batch ->
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                }.await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
