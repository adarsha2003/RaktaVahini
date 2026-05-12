package com.raktavahini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.raktavahini.ui.viewmodels.MainViewModel
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn

import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.components.PremiumCard
import com.raktavahini.ui.components.TrustBadge
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.unit.sp
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorProfileScreen(viewModel: MainViewModel, onBackToDashboard: () -> Unit, onDeleteAccount: () -> Unit) {
    val donor by viewModel.currentDonor.collectAsState()
    
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember(donor) { mutableStateOf(donor?.name ?: "") }
    var editPhone by remember(donor) { mutableStateOf(donor?.phoneNumber ?: "") }
    var editEmail by remember(donor) { mutableStateOf(donor?.email ?: "") }
    var editAddress by remember(donor) { mutableStateOf(donor?.address ?: "") }
    var editBloodGroup by remember(donor) { mutableStateOf(donor?.bloodGroup ?: "A+") }
    var editLastDonationDate by remember(donor) { mutableStateOf(donor?.lastDonationDate ?: 0L) }
    
    var bloodExpanded by remember { mutableStateOf(false) }
    

    val historyDatePickerState = rememberDatePickerState()
    var showHistoryDatePicker by remember { mutableStateOf(false) }
    
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val context = androidx.compose.ui.platform.LocalContext.current

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            WaveHeader(
                title = "My Profile",
                subtitle = "Manage your information and donation history",
                onBackClick = onBackToDashboard
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
            ) {
                // Profile Header Card - Centered Group
                PremiumCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 16.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = BloodRed.copy(alpha = 0.05f),
                            shape = CircleShape,
                            modifier = Modifier.size(100.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, BloodRed.copy(alpha = 0.2f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = donor?.bloodGroup ?: "--",
                                    color = BloodRed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 32.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = donor?.name ?: "Loading...",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = Black
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            donor?.let { TrustBadge(it.donationHistory.size) }
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(
                                color = WarningOrange.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "⭐ ${"%.1f".format(donor?.rating ?: 0f)}", 
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium, 
                                    fontWeight = FontWeight.Bold, 
                                    color = WarningOrange
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACCOUNT DETAILS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BloodRed,
                        letterSpacing = 1.sp
                    )
                    TextButton(onClick = { isEditing = !isEditing }) {
                        Text(
                            text = if (isEditing) "Cancel" else "Edit Profile",
                            fontWeight = FontWeight.Bold,
                            color = if (isEditing) Color.Gray else BloodRed
                        )
                    }
                }
                
                PremiumCard(modifier = Modifier.fillMaxWidth()) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRed, 
                                focusedLabelColor = BloodRed,
                                unfocusedBorderColor = LightGray
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ExposedDropdownMenuBox(
                            expanded = bloodExpanded,
                            onExpandedChange = { bloodExpanded = !bloodExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = editBloodGroup,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Blood Group") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRed, 
                                    focusedLabelColor = BloodRed,
                                    unfocusedBorderColor = LightGray
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = bloodExpanded,
                                onDismissRequest = { bloodExpanded = false }
                            ) {
                                bloodGroups.forEach { group ->
                                    DropdownMenuItem(
                                        text = { Text(group) },
                                        onClick = {
                                            editBloodGroup = group
                                            bloodExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRed, 
                                focusedLabelColor = BloodRed,
                                unfocusedBorderColor = LightGray
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRed, 
                                focusedLabelColor = BloodRed,
                                unfocusedBorderColor = LightGray
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Button(
                            onClick = {
                                viewModel.updateProfile(editName, editPhone, editEmail, editAddress, editBloodGroup, editLastDonationDate, donor?.isEligible ?: true,
                                    onSuccess = {
                                        isEditing = false
                                        Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                        ) {
                            Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        donor?.let { d ->
                            ProfileRowItem(Icons.Default.Person, "Name", d.name)
                            ProfileRowItem(Icons.Default.Favorite, "Blood Group", d.bloodGroup)
                            ProfileRowItem(Icons.Default.Phone, "Phone", d.phoneNumber)
                            ProfileRowItem(Icons.Default.Email, "Email", d.email)
                            ProfileRowItem(Icons.Default.LocationOn, "Address", d.address)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "VISIBILITY",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = BloodRed,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                PremiumCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Available for Donation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (donor?.isEligible == true) "You are visible to search" else "Your profile is hidden",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = donor?.isEligible ?: true,
                            onCheckedChange = { viewModel.toggleAvailability(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SuccessGreen
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "DONATION HISTORY",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = BloodRed,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                PremiumCard {
                    if (donor?.donationHistory?.isEmpty() == true) {
                        Text("No donation records found yet.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    } else {
                        donor?.donationHistory?.forEach { timestamp ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = InfoBlue.copy(alpha = 0.1f),
                                        shape = CircleShape,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.History, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp)), 
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(text = "Verified", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                            Divider(thickness = 0.5.dp, color = LightGray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = { showHistoryDatePicker = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Black)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log New Donation", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                TextButton(
                    onClick = onDeleteAccount,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = BloodRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Deactivate Account", color = BloodRed, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(60.dp))
            }
        }

        if (showHistoryDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showHistoryDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val selectedDate = historyDatePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        viewModel.logDonation(selectedDate, 
                            onSuccess = {
                                showHistoryDatePicker = false
                                Toast.makeText(context, "Donation logged!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }) { Text("Confirm", color = BloodRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showHistoryDatePicker = false }) { Text("Cancel", color = Color.Gray) }
                }
            ) {
                DatePicker(state = historyDatePickerState)
            }
        }
    }
}

@Composable
fun ProfileRowItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = BloodRed.copy(alpha = 0.05f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = BloodRed, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Black)
        }
    }
    Divider(thickness = 0.5.dp, color = LightGray)
}


@Composable
fun ProfileItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Divider(modifier = Modifier.padding(top = 8.dp), thickness = 0.5.dp, color = Color.LightGray)
    }
}
