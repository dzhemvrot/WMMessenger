package com.example.wmmessenger.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wmmessenger.data.model.Message

@Composable
fun TextMessageBubble(
    message: Message,
    isFromCurrentUser: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (message.replyToId != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isFromCurrentUser) Color(0x33FFFFFF) else Color(0x1A000000)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Replying to message",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isFromCurrentUser) Color.White.copy(alpha = 0.8f) else Color.DarkGray
                )
            }
        }
        Text(
            text = message.content,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isFromCurrentUser) Color.White else Color.Black
        )
    }
}
