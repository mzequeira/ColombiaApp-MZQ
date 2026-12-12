package co.marcelzequeira.colombiapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import co.marcelzequeira.colombiapp.ui.theme.BrandGreen
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenDark
import co.marcelzequeira.colombiapp.ui.theme.BrandPurple
import co.marcelzequeira.colombiapp.ui.theme.BrandPurpleLight

@Composable
fun ColombiaMapIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFCF7FA)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val width = size.width
            val height = size.height

            // Base Map silhouette of Colombia
            val mapPath = Path().apply {
                // Caribbean coast (North)
                moveTo(width * 0.42f, height * 0.12f)
                cubicTo(width * 0.48f, height * 0.10f, width * 0.53f, height * 0.14f, width * 0.58f, height * 0.22f) // Guajira
                lineTo(width * 0.55f, height * 0.32f) // Cesar / Norte de Santander
                lineTo(width * 0.75f, height * 0.40f) // Arauca
                lineTo(width * 0.82f, height * 0.55f) // Vichada (East)
                lineTo(width * 0.72f, height * 0.75f) // Guainía / Vaupés
                lineTo(width * 0.62f, height * 0.92f) // Amazonas (South)
                lineTo(width * 0.45f, height * 0.85f) // Putumayo
                lineTo(width * 0.38f, height * 0.70f) // Nariño (South West)
                lineTo(width * 0.35f, height * 0.50f) // Chocó (Pacific)
                cubicTo(width * 0.32f, height * 0.38f, width * 0.35f, height * 0.22f, width * 0.42f, height * 0.12f)
                close()
            }

            // Fill main region 1 (Amazonia / Pacific green)
            drawPath(
                path = mapPath,
                color = BrandGreen.copy(alpha = 0.25f)
            )

            // Outline of Colombia
            drawPath(
                path = mapPath,
                color = BrandGreenDark,
                style = Stroke(width = 3f)
            )

            // Highlighting active departments (Andina & Eje Cafetero - Purple region)
            val highlightedRegion = Path().apply {
                moveTo(width * 0.42f, height * 0.35f)
                lineTo(width * 0.58f, height * 0.32f)
                lineTo(width * 0.62f, height * 0.50f)
                lineTo(width * 0.52f, height * 0.60f)
                lineTo(width * 0.40f, height * 0.52f)
                close()
            }

            drawPath(
                path = highlightedRegion,
                color = BrandPurple
            )

            drawPath(
                path = highlightedRegion,
                color = BrandPurpleLight,
                style = Stroke(width = 2f)
            )

            // Internal department division lines
            val line1 = Path().apply {
                moveTo(width * 0.45f, height * 0.25f)
                lineTo(width * 0.55f, height * 0.32f)
                lineTo(width * 0.52f, height * 0.60f)
                lineTo(width * 0.62f, height * 0.92f)
            }
            drawPath(line1, color = BrandGreenDark.copy(alpha = 0.4f), style = Stroke(width = 1.5f))

            val line2 = Path().apply {
                moveTo(width * 0.35f, height * 0.50f)
                lineTo(width * 0.52f, height * 0.60f)
                lineTo(width * 0.82f, height * 0.55f)
            }
            drawPath(line2, color = BrandGreenDark.copy(alpha = 0.4f), style = Stroke(width = 1.5f))
        }
    }
}
