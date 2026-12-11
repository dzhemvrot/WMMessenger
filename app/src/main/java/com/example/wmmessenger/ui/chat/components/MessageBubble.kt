package com.example.wmmessenger.ui.chat.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.MessageType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    isFromCurrentUser: Boolean,
    onCustomActionClick: (CustomActionPayload) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onSelectReplyTo: (Message) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (message.type == MessageType.SYSTEM) {
        SystemMessageBubble(message = message, modifier = modifier)
        return
    }

    val bubbleShape = if (isFromCurrentUser) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    val bubbleBackgroundColor = if (isFromCurrentUser) {
        Color(0xFF007AFF) // Primary user message bubble color
    } else {
        Color.White // Recipient message bubble color
    }

    val timestampText = androidx.compose.runtime.remember(message.timestamp) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = if (isFromCurrentUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isFromCurrentUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            if (!isFromCurrentUser && message.senderName.isNotBlank()) {
                Text(
                    text = message.senderName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(bubbleBackgroundColor)
                    .combinedClickable(
                        onClick = { onSelectReplyTo(message) },
                        onLongClick = { onSelectReplyTo(message) }
                    )
                    .padding(10.dp)
            ) {
                Column {
                    when (message.type) {
                        MessageType.TEXT -> {
                            TextMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser
                            )
                        }
                        MessageType.IMAGE -> {
                            ImageMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser
                            )
                        }
                        MessageType.FILE -> {
                            FileMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser
                            )
                        }
                        MessageType.AUDIO -> {
                            AudioMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser
                            )
                        }
                        MessageType.CUSTOM_ACTION -> {
                            CustomActionMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser,
                                onCustomActionClick = onCustomActionClick
                            )
                        }
                        else -> {
                            TextMessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser
                            )
                        }
                    }

                    // Timestamp and delivery status footer
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            text = timestampText,
                            fontSize = 10.sp,
                            color = if (isFromCurrentUser) Color.White.copy(alpha = 0.75f) else Color.Gray,
                            style = MaterialTheme.typography.labelSmall
                        )

                        if (isFromCurrentUser) {
                            Spacer(modifier = Modifier.width(4.dp))
                            MessageDeliveryStatusIcon(
                                status = message.status,
                                onRetryClick = onRetryClick
                            )
                        }
                    }
                }
            }
        }
    }
}
