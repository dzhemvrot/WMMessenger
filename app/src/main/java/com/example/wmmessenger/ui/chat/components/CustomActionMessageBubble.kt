package com.example.wmmessenger.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message

@Composable
fun CustomActionMessageBubble(
    message: Message,
    isFromCurrentUser: Boolean,
    onCustomActionClick: (CustomActionPayload) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val payload = message.customAction ?: CustomActionPayload(
        actionType = "ACTION",
        title = message.content
    )

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFromCurrentUser) Color(0xFF1E3A8A) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (payload.actionType == "POLL") Icons.Default.Poll else Icons.Default.FlashOn,
                    contentDescription = "Action Icon",
                    tint = if (isFromCurrentUser) Color(0xFF93C5FD) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = payload.title ?: "Custom Action",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isFromCurrentUser) Color.White else Color.Black
                )
            }

            if (!payload.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = payload.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isFromCurrentUser) Color.White.copy(alpha = 0.8f) else Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (payload.actionData.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    payload.actionData.forEach { (key, value) ->
                        OutlinedButton(
                            onClick = {
                                onCustomActionClick(
                                    payload.copy(
                                        title = "$value ($key)",
                                        actionData = mapOf("selectedOption" to key, "selectedValue" to value)
                                    )
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isFromCurrentUser) Color.White else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = value, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                Button(
                    onClick = { onCustomActionClick(payload) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFromCurrentUser) Color(0xFF3B82F6) else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Perform Action", fontSize = 13.sp, color = Color.White)
                }
            }
        }
    }
}
