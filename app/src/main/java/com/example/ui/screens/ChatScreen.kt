package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.signOut
import com.example.model.AiModelOption
import com.example.model.AiPersona
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.ThemePreference
import com.example.ui.ChatUiModel
import com.example.ui.ChatViewModel
import com.example.ui.UiState
import com.example.ui.components.MarkdownText
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    currentUser: FirebaseUser,
    modifier: Modifier = Modifier
) {
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showConfigSheet by remember { mutableStateOf(false) }
    var conversationToRename by remember { mutableStateOf<Conversation?>(null) }
    var conversationToDelete by remember { mutableStateOf<Conversation?>(null) }

    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine.language = Locale.getDefault()
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        speakingMessageId = null
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        speakingMessageId = null
                    }
                })
                ttsReady = true
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun toggleSpeak(message: ChatMessage) {
        val engine = tts ?: return
        if (speakingMessageId == message.id) {
            engine.stop()
            speakingMessageId = null
        } else if (ttsReady) {
            val cleanText = message.text
                .replace(Regex("```[a-zA-Z]*\\n?"), "")
                .replace("```", "")
                .replace("**", "")
                .replace("`", "")
            speakingMessageId = message.id
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, message.id)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bitmap = decodeScaledBitmap(context, uri)
                if (bitmap != null) {
                    viewModel.attachImage(bitmap)
                } else {
                    snackbarHostState.showSnackbar("Unable to load selected image.")
                }
            }
        }
    }

    LaunchedEffect(uiModel.actionBannerMessage) {
        val msg = uiModel.actionBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp

        val drawerBody: @Composable () -> Unit = {
            ChatGptSidebarContent(
                user = currentUser,
                conversationsState = conversationsState,
                activeConversationId = uiModel.activeConversationId,
                selectedPersona = uiModel.selectedPersona,
                searchQuery = uiModel.searchQuery,
                onSearchChange = viewModel::updateSearchQuery,
                onNewChat = {
                    viewModel.startNewChat()
                    if (!isWideScreen) scope.launch { drawerState.close() }
                },
                onSelectPersona = { persona ->
                    viewModel.selectPersona(persona)
                    if (!isWideScreen) scope.launch { drawerState.close() }
                },
                onSelectConversation = { conv ->
                    viewModel.selectConversation(conv)
                    if (!isWideScreen) scope.launch { drawerState.close() }
                },
                onTogglePin = viewModel::togglePinConversation,
                onRequestRename = { conversationToRename = it },
                onRequestDelete = { conversationToDelete = it },
                onOpenSettings = {
                    showConfigSheet = true
                    if (!isWideScreen) scope.launch { drawerState.close() }
                },
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(300.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        drawerBody()
                    }
                }
            ) {
                ChatWorkspaceScaffold(
                    uiModel = uiModel,
                    messagesState = messagesState,
                    snackbarHostState = snackbarHostState,
                    showMenuButton = false,
                    speakingMessageId = speakingMessageId,
                    onOpenDrawer = {},
                    onNewChat = viewModel::startNewChat,
                    onOpenConfig = { showConfigSheet = true },
                    onInputChange = viewModel::updateInputText,
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearImage = viewModel::clearAttachedImage,
                    onSendOrStop = {
                        if (uiModel.isGenerating) viewModel.stopGeneration()
                        else viewModel.sendMessage()
                    },
                    onStarterPrompt = viewModel::sendStarterPrompt,
                    onPrefillPrompt = viewModel::updateInputText,
                    onSelectPersona = viewModel::selectPersona,
                    onEditMessage = viewModel::beginEditingMessage,
                    onCancelEdit = viewModel::cancelEditing,
                    onRegenerate = viewModel::regenerateLastResponse,
                    onToggleSpeak = ::toggleSpeak,
                    onRetryError = viewModel::regenerateLastResponse
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.widthIn(max = 312.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        drawerBody()
                    }
                }
            ) {
                ChatWorkspaceScaffold(
                    uiModel = uiModel,
                    messagesState = messagesState,
                    snackbarHostState = snackbarHostState,
                    showMenuButton = true,
                    speakingMessageId = speakingMessageId,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNewChat = viewModel::startNewChat,
                    onOpenConfig = { showConfigSheet = true },
                    onInputChange = viewModel::updateInputText,
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearImage = viewModel::clearAttachedImage,
                    onSendOrStop = {
                        if (uiModel.isGenerating) viewModel.stopGeneration()
                        else viewModel.sendMessage()
                    },
                    onStarterPrompt = viewModel::sendStarterPrompt,
                    onPrefillPrompt = viewModel::updateInputText,
                    onSelectPersona = viewModel::selectPersona,
                    onEditMessage = viewModel::beginEditingMessage,
                    onCancelEdit = viewModel::cancelEditing,
                    onRegenerate = viewModel::regenerateLastResponse,
                    onToggleSpeak = ::toggleSpeak,
                    onRetryError = viewModel::regenerateLastResponse
                )
            }
        }
    }

    if (showConfigSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showConfigSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            AiConfigBottomSheetContent(
                user = currentUser,
                selectedPersona = uiModel.selectedPersona,
                selectedModel = uiModel.selectedModel,
                themePreference = uiModel.themePreference,
                onSelectPersona = viewModel::selectPersona,
                onSelectModel = viewModel::selectModel,
                onSelectTheme = viewModel::setThemePreference,
                onSignOut = {
                    showConfigSheet = false
                    signOut(credentialManager = credentialManager, scope = scope)
                },
                onDone = { showConfigSheet = false }
            )
        }
    }

    conversationToRename?.let { conv ->
        var titleDraft by remember(conv.id) { mutableStateOf(conv.title) }
        AlertDialog(
            onDismissRequest = { conversationToRename = null },
            title = { Text("Rename chat") },
            text = {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { if (it.length <= 120) titleDraft = it },
                    singleLine = true,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameConversation(conv.id, titleDraft)
                        conversationToRename = null
                    },
                    enabled = titleDraft.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { conversationToRename = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    conversationToDelete?.let { conv ->
        AlertDialog(
            onDismissRequest = { conversationToDelete = null },
            title = { Text("Delete chat?") },
            text = {
                Text("This will delete \"${conv.title}\".")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteConversation(conv.id)
                        conversationToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { conversationToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ChatWorkspaceScaffold(
    uiModel: ChatUiModel,
    messagesState: UiState<List<ChatMessage>>,
    snackbarHostState: SnackbarHostState,
    showMenuButton: Boolean,
    speakingMessageId: String?,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onOpenConfig: () -> Unit,
    onInputChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    onSendOrStop: () -> Unit,
    onStarterPrompt: (String) -> Unit,
    onPrefillPrompt: (String) -> Unit,
    onSelectPersona: (AiPersona) -> Unit,
    onEditMessage: (ChatMessage) -> Unit,
    onCancelEdit: () -> Unit,
    onRegenerate: () -> Unit,
    onToggleSpeak: (ChatMessage) -> Unit,
    onRetryError: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ChatGptTopBar(
                persona = uiModel.selectedPersona,
                modelOption = uiModel.selectedModel,
                showMenuButton = showMenuButton,
                onOpenDrawer = onOpenDrawer,
                onOpenConfig = onOpenConfig,
                onNewChat = onNewChat
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (messagesState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onBackground,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }

                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorBannerCard(
                                message = messagesState.message,
                                onRetry = null
                            )
                        }
                    }

                    is UiState.Success -> {
                        val messages = messagesState.data
                        if (messages.isEmpty() && !uiModel.isGenerating) {
                            ChatGptEmptyState(
                                persona = uiModel.selectedPersona,
                                onSelectPrompt = onStarterPrompt,
                                onPrefillPrompt = onPrefillPrompt,
                                onSelectPersona = onSelectPersona,
                                onPickImage = onPickImage
                            )
                        } else {
                            MessageStreamList(
                                messages = messages,
                                isGenerating = uiModel.isGenerating,
                                streamingText = uiModel.streamingText,
                                generationError = uiModel.generationError,
                                speakingMessageId = speakingMessageId,
                                onEditMessage = onEditMessage,
                                onRegenerate = onRegenerate,
                                onToggleSpeak = onToggleSpeak,
                                onRetryError = onRetryError
                            )
                        }
                    }
                }
            }

            ChatGptComposerDock(
                inputText = uiModel.inputText,
                attachedImage = uiModel.attachedImage,
                isGenerating = uiModel.isGenerating,
                isEditing = uiModel.editingMessageId != null,
                onInputChange = onInputChange,
                onPickImage = onPickImage,
                onClearImage = onClearImage,
                onCancelEdit = onCancelEdit,
                onSendOrStop = onSendOrStop
            )
        }
    }
}

@Composable
private fun ChatGptTopBar(
    persona: AiPersona,
    modelOption: AiModelOption,
    showMenuButton: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenConfig: () -> Unit,
    onNewChat: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showMenuButton) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("drawer_toggle_button")
                ) {
                    TwoLineMenuIcon(
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Center Title + Model Dropdown Pill (like ChatGPT's "ChatGPT 4o >" header)
            Surface(
                onClick = onOpenConfig,
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mode_selector_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (persona == AiPersona.BALANCED) "Aether" else "Aether · ${persona.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = modelOption.shortBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Model and persona options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Right Compose New Chat Icon (square + pencil)
            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("new_chat_top_button")
            ) {
                ComposeSquareIcon(
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatGptEmptyState(
    persona: AiPersona,
    onSelectPrompt: (String) -> Unit,
    onPrefillPrompt: (String) -> Unit,
    onSelectPersona: (AiPersona) -> Unit,
    onPickImage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AetherEmblemMark(
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(44.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "What can I help with?",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        // ChatGPT-style quick action pill chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionChip(
                icon = Icons.Rounded.AddPhotoAlternate,
                iconTint = Color(0xFF38BDF8),
                label = "Analyze image",
                onClick = onPickImage
            )
            QuickActionChip(
                icon = Icons.Rounded.Code,
                iconTint = Color(0xFF60A5FA),
                label = "Code",
                onClick = {
                    onSelectPersona(AiPersona.CODER)
                    onPrefillPrompt("Write a clean solution for ")
                }
            )
            QuickActionChip(
                icon = Icons.Rounded.Summarize,
                iconTint = Color(0xFFF59E0B),
                label = "Summarize text",
                onClick = { onPrefillPrompt("Summarize the key points of:\n") }
            )
            QuickActionChip(
                icon = Icons.Rounded.Lightbulb,
                iconTint = Color(0xFFFBBF24),
                label = "Brainstorm",
                onClick = {
                    onSelectPersona(AiPersona.CREATIVE)
                    onSelectPrompt(AiPersona.CREATIVE.starterPrompts.first())
                }
            )
            QuickActionChip(
                icon = Icons.Rounded.School,
                iconTint = Color(0xFF34D399),
                label = "Help me learn",
                onClick = {
                    onSelectPersona(AiPersona.TUTOR)
                    onSelectPrompt(AiPersona.TUTOR.starterPrompts.first())
                }
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Subtle starter prompts list
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            persona.starterPrompts.take(3).forEachIndexed { idx, prompt ->
                Surface(
                    onClick = { onSelectPrompt(prompt) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("starter_prompt_$idx")
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MessageStreamList(
    messages: List<ChatMessage>,
    isGenerating: Boolean,
    streamingText: String,
    generationError: String?,
    speakingMessageId: String?,
    onEditMessage: (ChatMessage) -> Unit,
    onRegenerate: () -> Unit,
    onToggleSpeak: (ChatMessage) -> Unit,
    onRetryError: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText, isGenerating) {
        val totalItems = messages.size + (if (isGenerating) 1 else 0) + (if (generationError != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 780.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        itemsIndexed(
            items = messages,
            key = { _, msg -> msg.id.ifBlank { msg.hashCode() } }
        ) { index, message ->
            if (message.isUser) {
                ChatGptUserBubble(
                    message = message,
                    canEdit = !isGenerating,
                    onEdit = { onEditMessage(message) }
                )
            } else {
                val isLastModelMessage = index == messages.lastIndex && !isGenerating
                ChatGptAssistantResponse(
                    message = message,
                    isSpeaking = speakingMessageId == message.id,
                    showRegenerate = isLastModelMessage,
                    onToggleSpeak = { onToggleSpeak(message) },
                    onRegenerate = onRegenerate
                )
            }
        }

        if (isGenerating) {
            item(key = "streaming_bubble") {
                ChatGptStreamingResponse(streamingText = streamingText)
            }
        }

        if (!generationError.isNullOrBlank() && !isGenerating) {
            item(key = "error_banner") {
                ErrorBannerCard(
                    message = generationError,
                    onRetry = onRetryError
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatGptUserBubble(
    message: ChatMessage,
    canEdit: Boolean,
    onEdit: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .combinedClickable(
                        onClick = { showMenu = true },
                        onLongClick = { showMenu = true }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (message.hasImageAttachment) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Image attached",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Copy") },
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        showMenu = false
                    }
                )
                if (canEdit) {
                    DropdownMenuItem(
                        text = { Text("Edit message") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatGptAssistantResponse(
    message: ChatMessage,
    isSpeaking: Boolean,
    showRegenerate: Boolean,
    onToggleSpeak: () -> Unit,
    onRegenerate: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(1800)
            copied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AetherEmblemMark(
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            MarkdownText(
                markdown = message.text,
                modifier = Modifier.weight(1f)
            )
        }

        // Minimal ChatGPT-style icon-only action strip
        Row(
            modifier = Modifier.padding(start = 32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    clipboard.setText(AnnotatedString(message.text))
                    copied = true
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = "Copy response",
                    modifier = Modifier.size(17.dp),
                    tint = if (copied) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onToggleSpeak,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop reading aloud" else "Read aloud",
                    modifier = Modifier.size(18.dp),
                    tint = if (isSpeaking) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showRegenerate) {
                IconButton(
                    onClick = onRegenerate,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("regenerate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Regenerate response",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatGptStreamingResponse(streamingText: String) {
    val pulse = rememberInfiniteTransition(label = "stream_dot")
    val dotScale by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_scale"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                AetherEmblemMark(
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (streamingText.isNotBlank()) {
                MarkdownText(
                    markdown = streamingText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size((14 * dotScale).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onBackground)
            )
        }
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text(
                        text = "Retry",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatGptComposerDock(
    inputText: String,
    attachedImage: Bitmap?,
    isGenerating: Boolean,
    isEditing: Boolean,
    onInputChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    onCancelEdit: () -> Unit,
    onSendOrStop: () -> Unit
) {
    val canSend = isGenerating || inputText.isNotBlank() || attachedImage != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp)
            .padding(top = 6.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 780.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                width = 1.dp,
                color = if (isEditing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                AnimatedVisibility(visible = isEditing) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Editing message",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        IconButton(
                            onClick = onCancelEdit,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel editing",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = attachedImage != null) {
                    attachedImage?.let { bmp ->
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp, top = 6.dp, bottom = 6.dp)
                                .size(68.dp)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Selected image preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Surface(
                                onClick = onClearImage,
                                shape = CircleShape,
                                color = Color(0xCC0D0D0D),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove image",
                                        modifier = Modifier.size(13.dp),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // ChatGPT-style "+" attach button
                    IconButton(
                        onClick = onPickImage,
                        enabled = !isGenerating && !isEditing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("attach_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.attach_image_cd),
                            tint = if (!isGenerating && !isEditing) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp, vertical = 13.dp)
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.composer_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = onInputChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                            maxLines = 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_input")
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Signature circular white/black up-arrow send or stop button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = onSendOrStop,
                            enabled = canSend,
                            shape = CircleShape,
                            color = if (canSend) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("send_or_stop_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isGenerating) Icons.Rounded.Stop else Icons.Rounded.ArrowUpward,
                                    contentDescription = if (isGenerating) {
                                        stringResource(R.string.stop_generation_cd)
                                    } else {
                                        stringResource(R.string.send_message_cd)
                                    },
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Aether can make mistakes. Check important info.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ChatGptSidebarContent(
    user: FirebaseUser,
    conversationsState: UiState<List<Conversation>>,
    activeConversationId: String?,
    selectedPersona: AiPersona,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectPersona: (AiPersona) -> Unit,
    onSelectConversation: (Conversation) -> Unit,
    onTogglePin: (Conversation) -> Unit,
    onRequestRename: (Conversation) -> Unit,
    onRequestDelete: (Conversation) -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search pill + New Chat compose button row (exact ChatGPT drawer top layout)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(17.dp)
                                .clickable { onSearchChange("") }
                        )
                    }
                }
            }

            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("new_chat_button")
            ) {
                ComposeSquareIcon(
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // New chat row + Personas selector strip
        Surface(
            onClick = onNewChat,
            shape = RoundedCornerShape(10.dp),
            color = if (activeConversationId == null) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AetherEmblemMark(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "New chat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Compact Persona strip (like Explore GPTs in ChatGPT sidebar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiPersona.entries.forEach { persona ->
                val selected = persona == selectedPersona
                Surface(
                    onClick = { onSelectPersona(persona) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = personaIcon(persona),
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.background
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = persona.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.background
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Chronologically grouped chat list
        Box(modifier = Modifier.weight(1f)) {
            when (conversationsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = conversationsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                is UiState.Success -> {
                    val filtered = remember(conversationsState.data, searchQuery) {
                        if (searchQuery.isBlank()) conversationsState.data
                        else conversationsState.data.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                                it.lastMessagePreview.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    val grouped = remember(filtered) { groupConversationsByDate(filtered) }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) "No conversations yet" else "No matching chats",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            grouped.forEach { (sectionLabel, itemsInSection) ->
                                item(key = "header_$sectionLabel") {
                                    Text(
                                        text = sectionLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                                itemsIndexed(
                                    items = itemsInSection,
                                    key = { _, conv -> conv.id }
                                ) { _, conv ->
                                    SidebarConversationItem(
                                        conversation = conv,
                                        isSelected = conv.id == activeConversationId,
                                        onClick = { onSelectConversation(conv) },
                                        onTogglePin = { onTogglePin(conv) },
                                        onRename = { onRequestRename(conv) },
                                        onDelete = { onRequestDelete(conv) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // ChatGPT-style bottom account row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val photoUrl = user.photoUrl
                if (photoUrl != null) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Account avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (user.displayName?.firstOrNull() ?: user.email?.firstOrNull() ?: 'A').uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
                Text(
                    text = user.displayName?.takeIf { it.isNotBlank() } ?: user.email.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Settings and preferences",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarConversationItem(
    conversation: Conversation,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("conversation_item_${conversation.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (conversation.pinned) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = "Pinned",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(14.dp)
                        .padding(end = 2.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = conversation.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Chat options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (conversation.pinned) "Unpin" else "Pin") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (conversation.pinned) Icons.Outlined.PushPin else Icons.Rounded.PushPin,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.rename_conversation)) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_conversation)) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiConfigBottomSheetContent(
    user: FirebaseUser,
    selectedPersona: AiPersona,
    selectedModel: AiModelOption,
    themePreference: ThemePreference,
    onSelectPersona: (AiPersona) -> Unit,
    onSelectModel: (AiModelOption) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onSignOut: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Settings & Model",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = user.email.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onDone) {
                Text("Done")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "MODEL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AiModelOption.entries.forEach { option ->
                val isSelected = option == selectedModel
                Surface(
                    onClick = { onSelectModel(option) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh
                    else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_option_${option.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (option) {
                                AiModelOption.HYDROGEN_4 -> Icons.Rounded.AutoAwesome
                                AiModelOption.FLASH_3_8 -> Icons.Rounded.Bolt
                                AiModelOption.FLASH_LITE_3_5 -> Icons.Rounded.Speed
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PERSONA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AiPersona.entries.forEach { persona ->
                val isSelected = persona == selectedPersona
                Surface(
                    onClick = { onSelectPersona(persona) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh
                    else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = personaIcon(persona),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = persona.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = persona.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "COLOR SCHEME",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemePreference.entries.forEach { pref ->
                    val selected = pref == themePreference
                    Surface(
                        onClick = { onSelectTheme(pref) },
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (pref) {
                                    ThemePreference.SYSTEM -> "System"
                                    ThemePreference.DARK -> "Dark"
                                    ThemePreference.LIGHT -> "Light"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.background
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Surface(
            onClick = onSignOut,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sign_out),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun AetherEmblemMark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(
            width = size.minDimension * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val cx = size.width / 2f
        val cy = size.height / 2f
        val petalOffset = size.minDimension * 0.20f
        val petalW = size.minDimension * 0.34f
        val petalH = size.minDimension * 0.48f
        repeat(6) { idx ->
            rotate(degrees = idx * 60f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - petalW / 2f, cy - petalOffset - petalH / 2f),
                    size = Size(petalW, petalH),
                    cornerRadius = CornerRadius(petalW / 2f, petalW / 2f),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun TwoLineMenuIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.10f
        val startX = size.width * 0.12f
        drawLine(
            color = color,
            start = Offset(startX, size.height * 0.36f),
            end = Offset(size.width * 0.88f, size.height * 0.36f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(startX, size.height * 0.64f),
            end = Offset(size.width * 0.62f, size.height * 0.64f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ComposeSquareIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.095f
        val pad = size.minDimension * 0.14f
        val boxRight = size.width - pad * 1.3f
        val boxTop = pad * 1.4f
        val boxBottom = size.height - pad
        val corner = size.minDimension * 0.16f

        val path = Path().apply {
            moveTo(size.width * 0.54f, boxTop)
            lineTo(pad + corner, boxTop)
            quadraticTo(pad, boxTop, pad, boxTop + corner)
            lineTo(pad, boxBottom - corner)
            quadraticTo(pad, boxBottom, pad + corner, boxBottom)
            lineTo(boxRight - corner, boxBottom)
            quadraticTo(boxRight, boxBottom, boxRight, boxBottom - corner)
            lineTo(boxRight, size.height * 0.46f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.44f, size.height * 0.56f),
            end = Offset(size.width - pad * 0.7f, pad * 0.7f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

private fun groupConversationsByDate(conversations: List<Conversation>): List<Pair<String, List<Conversation>>> {
    if (conversations.isEmpty()) return emptyList()
    val nowMs = System.currentTimeMillis()
    val oneDayMs = TimeUnit.DAYS.toMillis(1)
    val sevenDaysMs = TimeUnit.DAYS.toMillis(7)

    val pinned = mutableListOf<Conversation>()
    val today = mutableListOf<Conversation>()
    val previous7Days = mutableListOf<Conversation>()
    val older = mutableListOf<Conversation>()

    for (conv in conversations) {
        if (conv.pinned) {
            pinned.add(conv)
            continue
        }
        val ts = (conv.updatedAt ?: conv.createdAt)?.toDate()?.time ?: nowMs
        val age = (nowMs - ts).coerceAtLeast(0L)
        when {
            age < oneDayMs -> today.add(conv)
            age < sevenDaysMs -> previous7Days.add(conv)
            else -> older.add(conv)
        }
    }

    return buildList {
        if (pinned.isNotEmpty()) add("Pinned" to pinned)
        if (today.isNotEmpty()) add("Today" to today)
        if (previous7Days.isNotEmpty()) add("Previous 7 Days" to previous7Days)
        if (older.isNotEmpty()) add("Older" to older)
    }
}

private fun personaIcon(persona: AiPersona): ImageVector = when (persona) {
    AiPersona.BALANCED -> Icons.Rounded.AutoAwesome
    AiPersona.CREATIVE -> Icons.Rounded.Palette
    AiPersona.CODER -> Icons.Rounded.Code
    AiPersona.TUTOR -> Icons.Rounded.School
    AiPersona.CONCISE -> Icons.Rounded.GraphicEq
}

private suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? =
    withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }
