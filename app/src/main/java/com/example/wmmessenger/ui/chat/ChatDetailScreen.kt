package com.example.wmmessenger.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.MessageStatus
import com.example.wmmessenger.data.model.MessageType
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.model.UserStatus
import com.example.wmmessenger.ui.chat.components.ChatDetailTopBar
import com.example.wmmessenger.ui.chat.components.MessageBubble
import com.example.wmmessenger.ui.chat.components.MessageInputBar
import com.example.wmmessenger.ui.theme.AppBackground
import com.example.wmmessenger.ui.theme.WMMessengerTheme

@Composable
fun ChatDetailScreen(
    viewModel: ChatDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearError()
        }
    }

    ChatDetailContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onInputTextChanged = viewModel::onInputTextChanged,
        onSendMessage = viewModel::onSendMessage,
        onSendImage = { url, caption ->
            viewModel.sendImageMessage(url, caption)
            viewModel.toggleAttachmentPicker(false)
        },
        onSendFile = { url, name ->
            viewModel.sendFileMessage(url, name)
            viewModel.toggleAttachmentPicker(false)
        },
        onSendAudio = { url, duration ->
            viewModel.sendAudioMessage(url, duration)
            viewModel.toggleAttachmentPicker(false)
        },
        onSendCustomAction = { actionType, title, desc, data ->
            viewModel.sendCustomActionMessage(actionType, title, desc, data)
            viewModel.toggleCustomActionPicker(false)
        },
        onRetryMessage = viewModel::onRetryMessage,
        onCustomActionClicked = viewModel::onCustomActionClicked,
        onSelectReplyTo = viewModel::onSelectReplyTo,
        onCancelReply = { viewModel.onSelectReplyTo(null) },
        onToggleAttachmentPicker = viewModel::toggleAttachmentPicker,
        onToggleCustomActionPicker = viewModel::toggleCustomActionPicker,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailContent(
    uiState: ChatDetailUiState,
    onBackClick: () -> Unit,
    onInputTextChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onSendImage: (String, String) -> Unit,
    onSendFile: (String, String) -> Unit,
    onSendAudio: (String, Long) -> Unit,
    onSendCustomAction: (String, String, String?, Map<String, String>) -> Unit,
    onRetryMessage: (String) -> Unit,
    onCustomActionClicked: (Message, CustomActionPayload) -> Unit,
    onSelectReplyTo: (Message) -> Unit,
    onCancelReply: () -> Unit,
    onToggleAttachmentPicker: (Boolean) -> Unit,
    onToggleCustomActionPicker: (Boolean) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val conversationTitle = uiState.conversation?.title ?: "Chat"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            ChatDetailTopBar(
                title = conversationTitle,
                recipientStatus = uiState.recipientStatus,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            MessageInputBar(
                inputText = uiState.inputText,
                onInputTextChanged = onInputTextChanged,
                onSendMessage = onSendMessage,
                onAttachmentClick = { onToggleAttachmentPicker(true) },
                onCustomActionClick = { onToggleCustomActionPicker(true) },
                replyingToMessage = uiState.replyingToMessage,
                onCancelReply = onCancelReply
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppBackground)
        ) {
            if (uiState.isLoading && uiState.messages.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.messages.isEmpty()) {
                Text(
                    text = "No messages yet. Send a message to start conversation!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.messages,
                        key = { it.id }
                    ) { message ->
                        val isFromCurrentUser = message.senderId == uiState.currentUserId
                        MessageBubble(
                            message = message,
                            isFromCurrentUser = isFromCurrentUser,
                            onCustomActionClick = { payload ->
                                onCustomActionClicked(message, payload)
                            },
                            onRetryClick = {
                                onRetryMessage(message.id)
                            },
                            onSelectReplyTo = {
                                onSelectReplyTo(message)
                            }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isAttachmentPickerOpen) {
        AttachmentPickerSheet(
            onDismiss = { onToggleAttachmentPicker(false) },
            onSendImage = onSendImage,
            onSendFile = onSendFile,
            onSendAudio = onSendAudio
        )
    }

    if (uiState.isCustomActionPickerOpen) {
        CustomActionPickerSheet(
            onDismiss = { onToggleCustomActionPicker(false) },
            onSendCustomAction = onSendCustomAction
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentPickerSheet(
    onDismiss: () -> Unit,
    onSendImage: (String, String) -> Unit,
    onSendFile: (String, String) -> Unit,
    onSendAudio: (String, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Send Attachment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option Selectors
            Column {
                OutlinedButton(
                    onClick = {
                        onSendImage(
                            "https://picsum.photos/600/400",
                            "Photo attachment"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = "Photo")
                    Text(text = "  Send Sample Photo", fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        onSendFile(
                            "https://example.com/docs/Specification.pdf",
                            "Project_Specification.pdf"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = "File")
                    Text(text = "  Send Sample PDF Document", fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        onSendAudio(
                            "https://example.com/audio/voice_note.mp3",
                            18000L
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Audiotrack, contentDescription = "Audio")
                    Text(text = "  Send Voice Note (0:18)", fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomActionPickerSheet(
    onDismiss: () -> Unit,
    onSendCustomAction: (String, String, String?, Map<String, String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Quick Action Shortcuts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onSendCustomAction(
                        "POLL",
                        "Team Standup Time",
                        "Select preferred meeting time for Standup",
                        mapOf("opt1" to "9:30 AM", "opt2" to "10:00 AM", "opt3" to "11:00 AM")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Poll, contentDescription = "Poll")
                Text(text = "  Create Team Poll", fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    onSendCustomAction(
                        "CODE_REVIEW",
                        "Code Review Request",
                        "Please review PR #42: Feature Messaging UI",
                        mapOf("prUrl" to "https://github.com/org/repo/pull/42")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Task, contentDescription = "Review")
                Text(text = "  Send Code Review Request", fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    onSendCustomAction(
                        "QUICK_VOTE",
                        "Architecture Approval",
                        "Approve Cloudflare Workers integration?",
                        mapOf("voteYes" to "Approve", "voteNo" to "Reject")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Star, contentDescription = "Vote")
                Text(text = "  Send Architecture Vote", fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(name = "Chat Detail Light", device = Devices.PHONE, showSystemUi = true)
@Composable
fun ChatDetailScreenPreview() {
    val sampleUser = User(id = "user_2", username = "alice", displayName = "Alice Smith", status = UserStatus.ONLINE)
    val sampleConv = Conversation(
        id = "conv_1",
        title = "Alice Smith",
        type = ConversationType.DIRECT,
        participants = listOf(sampleUser)
    )

    val sampleMessages = listOf(
        Message(
            id = "1",
            conversationId = "conv_1",
            senderId = "user_2",
            senderName = "Alice Smith",
            timestamp = System.currentTimeMillis() - 3600000,
            type = MessageType.TEXT,
            content = "Hello! Welcome to WMMessenger."
        ),
        Message(
            id = "2",
            conversationId = "conv_1",
            senderId = "current_user_1",
            senderName = "Me",
            timestamp = System.currentTimeMillis() - 1800000,
            type = MessageType.TEXT,
            content = "Thanks! The extensible message bubbles look great.",
            status = MessageStatus.READ
        ),
        Message(
            id = "3",
            conversationId = "conv_1",
            senderId = "user_2",
            senderName = "Alice Smith",
            timestamp = System.currentTimeMillis() - 900000,
            type = MessageType.CUSTOM_ACTION,
            content = "Product Review",
            customAction = CustomActionPayload(
                actionType = "POLL",
                title = "Design Review",
                description = "Choose option for UI layout",
                actionData = mapOf("a" to "Option A", "b" to "Option B")
            )
        ),
        Message(
            id = "4",
            conversationId = "conv_1",
            senderId = "system",
            senderName = "System",
            timestamp = System.currentTimeMillis() - 300000,
            type = MessageType.SYSTEM,
            content = "Messages are end-to-end encrypted."
        )
    )

    val previewState = ChatDetailUiState(
        conversation = sampleConv,
        messages = sampleMessages,
        currentUserId = "current_user_1",
        recipientStatus = "Online"
    )

    WMMessengerTheme {
        ChatDetailContent(
            uiState = previewState,
            onBackClick = {},
            onInputTextChanged = {},
            onSendMessage = {},
            onSendImage = { _, _ -> },
            onSendFile = { _, _ -> },
            onSendAudio = { _, _ -> },
            onSendCustomAction = { _, _, _, _ -> },
            onRetryMessage = {},
            onCustomActionClicked = { _, _ -> },
            onSelectReplyTo = {},
            onCancelReply = {},
            onToggleAttachmentPicker = {},
            onToggleCustomActionPicker = {}
        )
    }
}
