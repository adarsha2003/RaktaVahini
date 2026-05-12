package com.raktavahini.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktavahini.data.local.Donor
import com.raktavahini.ui.viewmodels.MainViewModel
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Error

import com.raktavahini.ui.components.*
import com.raktavahini.ui.theme.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySearchScreen(
    viewModel: MainViewModel,
    onChatWithDonor: (Donor) -> Unit,
    onBackToDashboard: () -> Unit
) {
    val searchResults by viewModel.searchResults.collectAsState()
    var bloodGroup by remember { mutableStateOf("A+") }
    var radius by remember { mutableStateOf(10f) }
    var expanded by remember { mutableStateOf(false) }
    
    var urgency by remember { mutableStateOf("Critical") }
    var urgencyExpanded by remember { mutableStateOf(false) }
    
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val urgencyLevels = listOf("Normal", "High", "Critical")
    val context = LocalContext.current
    val notificationHelper = remember { com.raktavahini.utils.NotificationHelper(context) }

    AppBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            WaveHeader(
                title = "Emergency Search",
                subtitle = "Find blood donors near you instantly",
                onBackClick = onBackToDashboard
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-20).dp)
            ) {
                PremiumCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 8.dp
                ) {
                    Text(
                        text = "SEARCH FILTERS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BloodRed,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = bloodGroup,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Blood Group") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRed,
                                    focusedLabelColor = BloodRed,
                                    unfocusedBorderColor = LightGray
                                ),
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                bloodGroups.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(selectionOption) },
                                        onClick = {
                                            bloodGroup = selectionOption
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))

                        ExposedDropdownMenuBox(
                            expanded = urgencyExpanded,
                            onExpandedChange = { urgencyExpanded = !urgencyExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = urgency,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Urgency") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = urgencyExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRed,
                                    focusedLabelColor = BloodRed,
                                    unfocusedBorderColor = LightGray
                                ),
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = urgencyExpanded,
                                onDismissRequest = { urgencyExpanded = false }
                            ) {
                                urgencyLevels.forEach { level ->
                                    DropdownMenuItem(
                                        text = { Text(level) },
                                        onClick = {
                                            urgency = level
                                            urgencyExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Search Radius", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Black)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("${radius.toInt()} km", style = MaterialTheme.typography.labelLarge, color = BloodRed, fontWeight = FontWeight.Black)
                    }
                    Slider(
                        value = radius,
                        onValueChange = { radius = it },
                        valueRange = 5f..50f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = BloodRed,
                            activeTrackColor = BloodRed,
                            inactiveTrackColor = LightGray
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { 
                                viewModel.searchDonors(bloodGroup, radius.toDouble(), 12.9716, 77.5946) 
                            },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Black)
                        ) {
                            Text("Search Now", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { 
                                Toast.makeText(context, "Emergency Broadcast Sent!", Toast.LENGTH_SHORT).show()
                                viewModel.broadcastEmergency(bloodGroup, urgency, 12.9716, 77.5946) {
                                    notificationHelper.showEmergencyNotification(bloodGroup, urgency, 12.9716, 77.5946)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Broadcast", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (searchResults.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(searchResults) { donor ->
                            DonorCard(
                                donor = donor, 
                                viewModel = viewModel, 
                                onRequest = { viewModel.sendRequestToDonor(donor) },
                                onChatWithDonor = { onChatWithDonor(donor) }
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(64.dp), tint = LightGray)
                            Text("Adjust filters to find donors", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonorCard(
    donor: Donor, 
    viewModel: MainViewModel, 
    onRequest: () -> Unit,
    onChatWithDonor: () -> Unit
) {
    val isMock = donor.id.startsWith("m")
    var showRateReportDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    PremiumCard(
        containerColor = if (isMock) Color.White.copy(alpha = 0.8f) else Color.White,
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = donor.name, 
                        style = MaterialTheme.typography.titleLarge, 
                        fontWeight = FontWeight.ExtraBold, 
                        color = Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!isMock) TrustBadge(donationCount = donor.donationHistory.size)
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WarningOrange.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "⭐ ${"%.1f".format(donor.rating)} (${donor.ratingCount})", 
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium, 
                            fontWeight = FontWeight.Bold, 
                            color = WarningOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Group: ${donor.bloodGroup}", 
                        style = MaterialTheme.typography.bodySmall, 
                        fontWeight = FontWeight.Bold,
                        color = BloodRed
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = donor.address, 
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGray,
                    maxLines = 1
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                BloodGroupBadge(group = donor.bloodGroup)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onChatWithDonor() },
                        color = SuccessGreen.copy(alpha = 0.1f),
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                    
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { 
                                onRequest()
                                Toast.makeText(context, "Request sent!", Toast.LENGTH_SHORT).show()
                            },
                        color = BloodRed,
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Favorite, contentDescription = "Request", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (showRateReportDialog) {
        RateReportDialog(
            donorName = donor.name,
            onRate = { rating ->
                viewModel.rateDonor(donor.id, rating) {
                    showRateReportDialog = false
                    Toast.makeText(context, "Rated Successfully!", Toast.LENGTH_SHORT).show()
                }
            },
            onReport = { reason ->
                viewModel.reportDonor(donor.id, reason) {
                    showRateReportDialog = false
                    Toast.makeText(context, "Report Submitted", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showRateReportDialog = false }
        )
    }
}

@Composable
fun RateReportDialog(
    donorName: String,
    onRate: (Float) -> Unit,
    onReport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableStateOf(5f) }
    var reportReason by remember { mutableStateOf("") }
    var isReporting by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(if (isReporting) "Report $donorName" else "Rate $donorName", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                if (!isReporting) {
                    Text("How was your experience?", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = rating,
                        onValueChange = { rating = it },
                        valueRange = 1f..5f,
                        steps = 3,
                        enabled = !isSubmitting,
                        colors = SliderDefaults.colors(thumbColor = WarningOrange, activeTrackColor = WarningOrange)
                    )
                    Text("${rating.toInt()} Stars", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = WarningOrange)
                } else {
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason for report") },
                        placeholder = { Text("e.g. Fake info, Not responding") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                
                TextButton(
                    onClick = { isReporting = !isReporting },
                    enabled = !isSubmitting
                ) {
                    Text(if (isReporting) "Switch to Rating" else "Report this Donor", color = BloodRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSubmitting = true
                    if (isReporting) onReport(reportReason) else onRate(rating)
                },
                enabled = !isSubmitting && (!isReporting || reportReason.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Submit")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Cancel", color = Color.Gray) }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp)
    )
}

