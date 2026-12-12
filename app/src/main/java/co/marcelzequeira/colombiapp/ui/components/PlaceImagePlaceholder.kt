package co.marcelzequeira.colombiapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import co.marcelzequeira.colombiapp.ui.theme.BrandGreen
import co.marcelzequeira.colombiapp.ui.theme.BrandPurple

@Composable
fun PlaceImagePlaceholder(
    imageType: String,
    modifier: Modifier = Modifier
) {
    val (gradientColors, icon, tint) = when (imageType) {
        "cocora" -> Triple(
            listOf(Color(0xFF86EFAC), Color(0xFF15803D), Color(0xFF14532D)),
            Icons.Default.Park,
            Color.White
        )
        "cartagena" -> Triple(
            listOf(Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFF991B1B)),
            Icons.Default.LocationCity,
            Color.White
        )
        "villadeleyva" -> Triple(
            listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF1E3A8A)),
            Icons.Default.Landscape,
            Color.White
        )
        "guatape" -> Triple(
            listOf(Color(0xFF6EE7B7), Color(0xFF0D9488), Color(0xFF115E59)),
            Icons.Default.Water,
            Color.White
        )
        else -> Triple(
            listOf(BrandGreen, BrandPurple),
            Icons.Default.Landscape,
            Color.White
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Brush.verticalGradient(gradientColors)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle artistic waves
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = size.width * 0.4f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = size.width * 0.3f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.9f)
            )
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.height(56.dp)
        )
    }
}
