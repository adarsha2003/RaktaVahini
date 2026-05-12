package com.raktavahini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktavahini.ui.viewmodels.MainViewModel
import com.raktavahini.data.local.EmergencyAlert
import java.text.SimpleDateFormat
import java.util.*

import com.raktavahini.ui.components.*
import com.raktavahini.ui.theme.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(viewModel: MainViewModel, onBackToDashboard: () -> Unit) {
    val alerts by viewModel.receivedAlerts.collectAsState()
    val receivedRequests by viewModel.receivedRequests.collectAsState()
    val sentRequests by viewModel.sentRequests.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Global Alerts", "Received", "My Sent")

    LaunchedEffect(Unit) {
        viewModel.loadRequests()
    }

    AppBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            WaveHeader(
                title = "Notifications",
                subtitle = "Track requests and global emergency alerts",
                onBackClick = onBackToDashboard
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = BloodRed,
                        divider = {},
                        indicator = { tabPositions ->
                            TabRowDefaults.Indicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = BloodRed,
                                height = 3.dp
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { 
                                    Text(
                                        text = title, 
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selectedTab == index) FontWeight.Black else FontWeight.Bold,
                                        color = if (selectedTab == index) BloodRed else Color.Gray
                                    ) 
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> AlertList(alerts)
                        1 -> RequestList(receivedRequests, isDonor = true, onUpdateStatus = { id, status -> viewModel.updateRequestStatus(id, status) })
                        2 -> RequestList(sentRequests, isDonor = false, onUpdateStatus = { id, status -> viewModel.updateRequestStatus(id, status) })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun AlertList(alerts: List<EmergencyAlert>) {
    if (alerts.isEmpty()) {
        EmptyState("No global alerts yet.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(alerts) { alert -> AlertCard(alert) }
        }
    }
}

@Composable
fun RequestList(requests: List<com.raktavahini.data.local.BloodRequest>, isDonor: Boolean, onUpdateStatus: (String, String) -> Unit) {
    if (requests.isEmpty()) {
        EmptyState(if (isDonor) "No direct requests yet." else "You haven't sent any requests.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(requests) { request -> RequestCard(request, isDonor, onUpdateStatus) }
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = LightGray)
            Text(message, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RequestCard(request: com.raktavahini.data.local.BloodRequest, isDonor: Boolean, onUpdateStatus: (String, String) -> Unit) {
    val statusColor = when (request.status) {
        "Pending" -> WarningOrange
        "Accepted" -> SuccessGreen
        "Completed" -> InfoBlue
        else -> Color.Gray
    }

    PremiumCard(elevation = 4.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = BloodRed.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "GROUP: ${request.bloodGroup}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = BloodRed
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        text = request.status.uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = statusColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (isDonor) "Requester: ${request.receiverName}" else "Donor: ${request.donorName.ifBlank { "System Donor" }}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )
            
            if (request.status == "Accepted") {
                val contactPhone = if (isDonor) request.receiverPhone else request.donorPhone
                if (contactPhone.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Contact: $contactPhone", style = MaterialTheme.typography.bodySmall, color = DarkGray, fontWeight = FontWeight.Bold)
                }
            }

            if (isDonor && request.status != "Completed") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    if (request.status == "Pending") {
                        Button(
                            onClick = { onUpdateStatus(request.id, "Accepted") },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Accept Request", fontWeight = FontWeight.Bold)
                        }
                    } else if (request.status == "Accepted") {
                        Button(
                            onClick = { onUpdateStatus(request.id, "Completed") },
                            colors = ButtonDefaults.buttonColors(containerColor = InfoBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Mark Completed", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertCard(alert: EmergencyAlert) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = dateFormat.format(Date(alert.timestamp))
    val isCritical = alert.urgency == "Critical"

    PremiumCard(
        border = if (isCritical) androidx.compose.foundation.BorderStroke(2.dp, BloodRed.copy(alpha = 0.3f)) else null,
        elevation = 4.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = if (isCritical) BloodRed.copy(alpha = 0.1f) else InfoBlue.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCritical) Icons.Default.Warning else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isCritical) BloodRed else InfoBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "NEED ${alert.bloodGroup}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = if (isCritical) BloodRed else Black
                    )
                    Text(text = dateString, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Request from ${alert.senderName}", 
                    style = MaterialTheme.typography.bodyMedium, 
                    fontWeight = FontWeight.Bold,
                    color = DarkGray
                )
                if (alert.senderPhone.isNotBlank()) {
                    Text(text = "Call: ${alert.senderPhone}", style = MaterialTheme.typography.bodySmall, color = BloodRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

