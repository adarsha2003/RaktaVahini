package com.raktavahini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.vector.ImageVector

import com.raktavahini.ui.components.AppBackground
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.raktavahini.ui.viewmodels.MainViewModel
import com.raktavahini.ui.components.PremiumCard
import java.util.Calendar

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToBloodBank: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToCamps: () -> Unit,
    onNavigateToShareStory: () -> Unit,
    onLogout: () -> Unit
) {
    val donor by viewModel.currentDonor.collectAsState()
    val receivedRequests by viewModel.receivedRequests.collectAsState()
    var showDeclarationDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadRequests()
    }

    val isDeclarationCompleted = remember(donor) {
        val lastDate = donor?.lastHealthDeclarationDate ?: 0L
        if (lastDate == 0L) return@remember false
        
        val today = Calendar.getInstance()
        val declarationDate = Calendar.getInstance().apply { timeInMillis = lastDate }
        
        today.get(Calendar.YEAR) == declarationDate.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_YEAR) == declarationDate.get(Calendar.DAY_OF_YEAR)
    }

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Premium Wave Header
                WaveHeader(
                    title = "Welcome back,",
                    subtitle = donor?.name ?: "Donor"
                )

                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    // 2. Donation Impact Stats - Refined
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-30).dp)
                            .shadow(16.dp, RoundedCornerShape(28.dp)),
                        color = BloodRed,
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MY IMPACT",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${(donor?.donationHistory?.size ?: 0) * 3} Lives Saved",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = donor?.bloodGroup ?: "--",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Black
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Grid of Actions - Improved Design
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ActionCard(
                            text = "Find Blood",
                            icon = Icons.Default.Search,
                            color = BloodRed,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSearch
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        ActionCard(
                            text = "Blood Banks",
                            icon = Icons.Default.LocationOn,
                            color = InfoBlue,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToBloodBank
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        ActionCard(
                            text = "History",
                            icon = Icons.Default.History,
                            color = SuccessGreen,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToHistory
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        ActionCard(
                            text = "Health Status",
                            icon = Icons.Default.HealthAndSafety,
                            color = WarningOrange,
                            modifier = Modifier.weight(1f),
                            onClick = { showDeclarationDialog = true },
                            trailingText = if (isDeclarationCompleted) "Verified" else "Update"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        ActionCard(
                            text = "Camps",
                            icon = Icons.Default.Event,
                            color = DarkRed,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCamps
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        ActionCard(
                            text = "Share Story",
                            icon = Icons.Default.Share,
                            color = InfoBlue,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToShareStory
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 4. Information Note - Glassy Style
                    GlassyCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = InfoBlue.copy(alpha = 0.1f),
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Your small donation can save up to three lives. Stay healthy and keep donating!",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkGray,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            // Floating Header Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateToNotifications,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Box {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                        if (receivedRequests.isNotEmpty()) {
                            Surface(
                                color = Color.Yellow,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BloodRed)
                            ) {}
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onNavigateToProfile,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                }
            }
        }
    }

    if (showDeclarationDialog) {
        HealthDeclarationDialog(
            isCompleted = isDeclarationCompleted,
            isAvailable = donor?.isEligible == true,
            onConfirm = {
                viewModel.confirmHealthDeclaration {
                    showDeclarationDialog = false
                    Toast.makeText(context, "Status Updated!", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showDeclarationDialog = false }
        )
    }
}


@Composable
fun ActionCard(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        color = Color.White,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, LightGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = color.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                }
            }
            
            Column {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    lineHeight = 18.sp
                )
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (trailingText == "Done") SuccessGreen else WarningOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun HealthDeclarationDialog(
    isCompleted: Boolean,
    isAvailable: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Daily Health Declaration",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                if (isCompleted) {
                    Text("You have already completed your health declaration for today. Thank you for keeping our community safe!")
                } else if (!isAvailable) {
                    Text("You are currently marked as not eligible for donation. Please update your status or contact support if you believe this is an error.")
                } else {
                    Text("I confirm that I am in good health today, have no symptoms of illness, and meet all the eligibility criteria to donate blood.")
                }
            }
        },
        confirmButton = {
            if (!isCompleted && isAvailable) {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    Text("I Confirm")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("OK", color = BloodRed)
                }
            }
        },
        dismissButton = {
            if (!isCompleted && isAvailable) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}
