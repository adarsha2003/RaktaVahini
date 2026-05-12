package com.raktavahini.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.components.GlassyCard
import com.raktavahini.ui.components.PremiumCard
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilestoneShareScreen(
    viewModel: MainViewModel,
    onBackToDashboard: () -> Unit
) {
    val donor by viewModel.currentDonor.collectAsState()
    val context = LocalContext.current

    val donationsCount = donor?.donationHistory?.size ?: 0
    val livesSaved = donationsCount * 3
    
    val badgeTier = when {
        donationsCount == 0 -> "Donor Candidate"
        donationsCount in 1..2 -> "Bronze Life-Saver"
        donationsCount in 3..4 -> "Silver Hero"
        donationsCount in 5..9 -> "Gold Champion"
        else -> "Platinum Guardian"
    }

    val badgeColor = when {
        donationsCount == 0 -> Color.Gray
        donationsCount in 1..2 -> WarningOrange
        donationsCount in 3..4 -> InfoBlue
        donationsCount in 5..9 -> SuccessGreen
        else -> BloodRed
    }

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Share Impact", fontWeight = FontWeight.ExtraBold) },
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Celebrate Your Journey",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Text(
                    text = "Inspire your community by sharing your certified milestone card",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Render Graphic Custom Story Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    shape = RoundedCornerShape(32.dp),
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(BloodRed, Black)
                                )
                            )
                    ) {
                        // Decorative Background Elements
                        Surface(
                            color = Color.White.copy(alpha = 0.05f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(300.dp)
                                .offset(x = 100.dp, y = (-50).dp)
                        ) {}
                        
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top branding
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RaktaVahini",
                                    color = Color.White.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = badgeColor,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = badgeTier,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            // Center Circle Badge
                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                modifier = Modifier.size(120.dp),
                                shadowElevation = 12.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = BloodRed,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = donor?.bloodGroup ?: "A+",
                                            color = Black,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            // User Impact Details
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = donor?.name ?: "Valued Donor",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (donationsCount > 0) "I saved up to $livesSaved lives!" else "Ready to Save Lives",
                                    color = WarningOrange,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Every Drop Counts • Certified Life Saver",
                                    color = Color.White.copy(alpha = 0.6f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Share Button
                Button(
                    onClick = {
                        val shareText = "I am proud to be a $badgeTier on RaktaVahini! I've saved $livesSaved lives through blood donation. Join me in saving lives today! Download RaktaVahini."
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Milestone via")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Story", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Milestone Goals List
                Text(
                    text = "Unlock Next Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGray,
                    modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp)
                )

                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MilestoneGoalRow(title = "Bronze Life-Saver", count = "1 Donation", unlocked = donationsCount >= 1)
                        MilestoneGoalRow(title = "Silver Hero", count = "3 Donations", unlocked = donationsCount >= 3)
                        MilestoneGoalRow(title = "Gold Champion", count = "5 Donations", unlocked = donationsCount >= 5)
                        MilestoneGoalRow(title = "Platinum Guardian", count = "10 Donations", unlocked = donationsCount >= 10)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MilestoneGoalRow(title: String, count: String, unlocked: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (unlocked) SuccessGreen else Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                color = if (unlocked) Black else Color.Gray
            )
        }
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall,
            color = if (unlocked) SuccessGreen else Color.Gray,
            fontWeight = FontWeight.Bold
        )
    }
}
