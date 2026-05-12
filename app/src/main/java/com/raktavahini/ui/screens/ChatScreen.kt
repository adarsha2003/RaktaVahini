package com.raktavahini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktavahini.data.local.ChatMessage
import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.viewmodels.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    donorId: String,
    donorName: String,
    viewModel: MainViewModel,
    onBackToSearch: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val currentUser by viewModel.currentDonor.collectAsState()
    val currentUserId = currentUser?.id ?: "me"

    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(donorId, donorName) {
        viewModel.setActiveChatPeer(donorId, donorName)
    }

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    TopAppBar(
                        title = { 
                            Column {
                                Text(donorName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Secure Peer Connection", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                            titleContentColor = Black
                        ),
                        navigationIcon = {
                            IconButton(onClick = onBackToSearch) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = BloodRed)
                            }
                        }
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Type secure message...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRed,
                                unfocusedBorderColor = Color.LightGray
                            ),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(
                            onClick = {
                                viewModel.sendChatMessage(inputText)
                                inputText = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(BloodRed, shape = RoundedCornerShape(24.dp))
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { msg ->
                    val isMine = msg.senderId == currentUserId
                    ChatBubble(msg = msg, isMine = isMine)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage, isMine: Boolean) {
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMine) 16.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 16.dp
                ),
                color = if (isMine) BloodRed else Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = msg.messageText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMine) Color.White else Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = timeFormat.format(Date(msg.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
