package com.raktavahini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktavahini.ui.viewmodels.MainViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Add

import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.components.PremiumCard
import com.raktavahini.ui.components.WaveHeader
import com.raktavahini.ui.components.EmptyState
import com.raktavahini.ui.theme.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationHistoryScreen(viewModel: MainViewModel, onBackToDashboard: () -> Unit) {
    val donor by viewModel.currentDonor.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val context = androidx.compose.ui.platform.LocalContext.current

    AppBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            WaveHeader(
                title = "Donation History",
                subtitle = "Track your contribution to saving lives",
                onBackClick = onBackToDashboard
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
            ) {
                if (donor?.donationHistory?.isEmpty() == true) {
                    EmptyState("You haven't logged any donations yet.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        items(donor?.donationHistory ?: emptyList()) { timestamp ->
                            HistoryCard(timestamp)
                        }
                    }
                }

                // Custom FAB
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 20.dp)
                        .size(64.dp)
                        .shadow(12.dp, CircleShape, spotColor = BloodRed)
                        .clickable { showDatePicker = true },
                    color = BloodRed,
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = "Log Donation", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val selectedDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        viewModel.logDonation(selectedDate,
                            onSuccess = {
                                showDatePicker = false
                                android.widget.Toast.makeText(context, "Donation logged!", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }) { Text("Confirm", color = BloodRed, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = Color.Gray) }
                },
                shape = RoundedCornerShape(28.dp)
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Composable
fun HistoryCard(timestamp: Long) {
    val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    
    PremiumCard(elevation = 4.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = InfoBlue.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.History, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(28.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateFormat.format(Date(timestamp)), 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Black,
                    color = Black
                )
                Text(
                    text = dayFormat.format(Date(timestamp)), 
                    style = MaterialTheme.typography.labelMedium, 
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Surface(
                color = SuccessGreen.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "VERIFIED",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

