package com.raktavahini.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrustBadge(donationCount: Int) {
    if (donationCount == 0) return

    val badgeText = when {
        donationCount >= 3 -> "🏆 Regular Donor"
        donationCount >= 1 -> "✔ Trusted Donor"
        else -> ""
    }

    val badgeColor = when {
        donationCount >= 3 -> Color(0xFFFFD700) // Gold
        donationCount >= 1 -> Color(0xFF4CAF50) // Green
        else -> Color.Gray
    }

    val textColor = if (donationCount >= 3) Color.Black else Color.White

    Surface(
        color = badgeColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = textColor
            )
        }
    }
}
