package com.raktavahini.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktavahini.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun AppBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle artistic blobs
            drawCircle(
                color = BloodRed.copy(alpha = 0.03f),
                radius = size.width * 0.4f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.9f, size.height * 0.1f)
            )
            drawCircle(
                color = InfoBlue.copy(alpha = 0.03f),
                radius = size.width * 0.6f,
                center = androidx.compose.ui.geometry.Offset(size.width * -0.1f, size.height * 0.6f)
            )
            
            // Subtle Grid Pattern for tech-premium look
            val step = 40.dp.toPx()
            for (x in 0..(size.width / step).toInt()) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.02f),
                    start = androidx.compose.ui.geometry.Offset(x * step, 0f),
                    end = androidx.compose.ui.geometry.Offset(x * step, size.height),
                    strokeWidth = 1f
                )
            }
            for (y in 0..(size.height / step).toInt()) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.02f),
                    start = androidx.compose.ui.geometry.Offset(0f, y * step),
                    end = androidx.compose.ui.geometry.Offset(size.width, y * step),
                    strokeWidth = 1f
                )
            }

            // Soft Top Flare
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.15f), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width / 2, 0f),
                    radius = size.width
                ),
                radius = size.width,
                center = androidx.compose.ui.geometry.Offset(size.width / 2, 0f)
            )
        }
        content()
    }
}

@Composable
fun WaveHeader(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.7f)
                quadraticBezierTo(
                    size.width * 0.75f, size.height * 0.95f,
                    size.width * 0.5f, size.height * 0.85f
                )
                quadraticBezierTo(
                    size.width * 0.25f, size.height * 0.75f,
                    0f, size.height * 0.9f
                )
                close()
            }
            // Main Wave
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(BloodGradientStart, BloodGradientEnd)
                )
            )
            
            // Glassy Reflection Overlay
            val reflectionPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.3f)
                quadraticBezierTo(size.width * 0.5f, size.height * 0.45f, 0f, size.height * 0.2f)
                close()
            }
            drawPath(
                path = reflectionPath,
                color = Color.White.copy(alpha = 0.08f)
            )
        }

        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(top = 16.dp, start = 8.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = if (onBackClick != null) 50.dp else 0.dp)
                .align(Alignment.CenterStart)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    elevation: androidx.compose.ui.unit.Dp = 12.dp,
    containerColor: Color = PremiumCardSurface,
    border: androidx.compose.foundation.BorderStroke? = androidx.compose.foundation.BorderStroke(0.5.dp, PremiumBorder),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .padding(vertical = 8.dp)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(28.dp),
                spotColor = BloodRed.copy(alpha = 0.15f),
                ambientColor = Color.Black.copy(alpha = 0.05f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            content()
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Info, 
                contentDescription = null, 
                modifier = Modifier.size(64.dp), 
                tint = LightGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun GlassyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(GlassySurface),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            content()
        }
    }
}

@Composable
fun BloodGroupBadge(
    group: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BloodRed,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = group,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

