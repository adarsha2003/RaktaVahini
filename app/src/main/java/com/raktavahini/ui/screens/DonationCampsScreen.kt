package com.raktavahini.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktavahini.data.local.DonationCamp
import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.components.GlassyCard
import com.raktavahini.ui.components.PremiumCard
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationCampsScreen(
    viewModel: MainViewModel,
    onBackToDashboard: () -> Unit
) {
    val camps by viewModel.donationCamps.collectAsState()
    val bookedSlot by viewModel.bookedCampSlot.collectAsState()
    var selectedCampForSlot by remember { mutableStateOf<DonationCamp?>(null) }
    val context = LocalContext.current

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Donation Camps", fontWeight = FontWeight.ExtraBold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = BloodRed
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBackToDashboard) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Active Confirmed Ticket Section
                bookedSlot?.let { booking ->
                    val bookedCamp = camps.find { it.id == booking.first }
                    if (bookedCamp != null) {
                        Text(
                            text = "Your Appointment Ticket",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        PremiumCard(
                            containerColor = SuccessGreen,
                            elevation = 4.dp
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Confirmed Slot",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "QR Ready",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Text(
                                    text = bookedCamp.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = bookedCamp.organizer,
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Event, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = bookedCamp.dateStr, color = Color.White, style = MaterialTheme.typography.bodySmall)
                                    
                                    Spacer(modifier = Modifier.width(16.dp))
                                    
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = booking.second, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = Color.White.copy(alpha = 0.3f), thickness = 0.5.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                TextButton(
                                    onClick = { 
                                        viewModel.cancelCampBooking() 
                                        Toast.makeText(context, "Appointment Cancelled", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.align(Alignment.End),
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cancel Booking", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                Text(
                    text = "Upcoming Local Drives",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Text(
                    text = "Select a camp to reserve your direct donation slot",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                camps.forEach { camp ->
                    val isSelectedForSlots = selectedCampForSlot?.id == camp.id
                    val isAlreadyBooked = bookedSlot?.first == camp.id
                    
                    PremiumCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAlreadyBooked) {
                                selectedCampForSlot = if (isSelectedForSlots) null else camp
                            }
                    ) {
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = BloodRed.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = camp.dateStr,
                                        color = BloodRed,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                
                                Text(
                                    text = "${camp.startTime} - ${camp.endTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DarkGray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = camp.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Black
                            )
                            Text(
                                text = "By ${camp.organizer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BloodRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = camp.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkGray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Demanded Groups: ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                camp.availableBloodTypes.forEach { bg ->
                                    Text(
                                        text = "$bg ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BloodRed,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            if (isAlreadyBooked) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    color = SuccessGreen.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Slot Reserved",
                                        color = SuccessGreen,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(8.dp),
                                        fontWeight = FontWeight.Bold,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            } else if (isSelectedForSlots) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = LightGray, thickness = 0.5.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Text(
                                    text = "Select Time Slot",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BloodRed,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    camp.timeSlots.forEach { slotTime ->
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(12.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, BloodRed.copy(alpha = 0.3f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.bookCampSlot(camp.id, slotTime)
                                                    selectedCampForSlot = null
                                                    Toast.makeText(context, "Slot Confirmed!", Toast.LENGTH_SHORT).show()
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = BloodRed, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(text = slotTime, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                }
                                                Text(
                                                    text = "Book",
                                                    color = BloodRed,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Tap to view & book slots",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InfoBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
