package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PickleJarDrawing(
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFE65100) // Deep Orange for Mango/Red Chilli, or Green for Green Chilli
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Colors
        val jarGlassColor = Color(0x33B0BEC5)
        val jarBorderColor = Color(0xFF78909C)
        val capColor = accentColor
        val stringColor = Color(0xFF8D6E63)
        val foodInsideColor = accentColor.copy(alpha = 0.85f)
        val mustardOilColor = Color(0xFFFFB300).copy(alpha = 0.5f)

        // 1. Draw Oil/Liquid in Jar (fill bottom 65% of jar)
        drawRoundRect(
            color = mustardOilColor,
            topLeft = Offset(w * 0.18f, h * 0.35f),
            size = Size(w * 0.64f, h * 0.53f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // 2. Draw Pickle Chunks/Spices inside
        // Draw 3 mango/chilli chunks
        drawCircle(color = foodInsideColor, radius = w * 0.09f, center = Offset(w * 0.38f, h * 0.68f))
        drawCircle(color = foodInsideColor, radius = w * 0.11f, center = Offset(w * 0.60f, h * 0.60f))
        drawCircle(color = foodInsideColor, radius = w * 0.08f, center = Offset(w * 0.45f, h * 0.50f))
        // Seeds/spices dots
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.015f, center = Offset(w * 0.32f, h * 0.45f))
        drawCircle(color = Color(0xFFD4AF37), radius = w * 0.015f, center = Offset(w * 0.55f, h * 0.72f))
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.012f, center = Offset(w * 0.42f, h * 0.59f))
        drawCircle(color = Color(0xFFD4AF37), radius = w * 0.015f, center = Offset(w * 0.68f, h * 0.48f))

        // 3. Draw Jar Glass Body Border
        drawRoundRect(
            color = jarBorderColor,
            topLeft = Offset(w * 0.18f, h * 0.28f),
            size = Size(w * 0.64f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.03f)
        )

        // Jar Neck line
        drawRoundRect(
            color = jarBorderColor,
            topLeft = Offset(w * 0.32f, h * 0.22f),
            size = Size(w * 0.36f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
            style = Stroke(width = w * 0.03f)
        )

        // 4. Draw Traditional Fabric Cap on Lid
        val capPath = Path().apply {
            moveTo(w * 0.26f, h * 0.24f)
            lineTo(w * 0.74f, h * 0.24f)
            lineTo(w * 0.80f, h * 0.10f)
            quadraticTo(w * 0.50f, h * 0.05f, w * 0.20f, h * 0.10f)
            close()
        }
        drawPath(path = capPath, color = capColor)

        // Fabric details / folds
        drawLine(Color.White.copy(alpha = 0.3f), Offset(w * 0.35f, h * 0.10f), Offset(w * 0.33f, h * 0.24f), strokeWidth = w * 0.015f)
        drawLine(Color.White.copy(alpha = 0.3f), Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.24f), strokeWidth = w * 0.015f)
        drawLine(Color.White.copy(alpha = 0.3f), Offset(w * 0.65f, h * 0.10f), Offset(w * 0.67f, h * 0.24f), strokeWidth = w * 0.015f)

        // 5. Draw Tied String on the Lid Neck
        drawLine(
            color = stringColor,
            start = Offset(w * 0.28f, h * 0.24f),
            end = Offset(w * 0.72f, h * 0.24f),
            strokeWidth = w * 0.025f
        )
        // Draw string bow / loose ends hanging
        drawCircle(color = stringColor, radius = w * 0.03f, center = Offset(w * 0.32f, h * 0.24f))
        val threadHangPath = Path().apply {
            moveTo(w * 0.32f, h * 0.24f)
            quadraticTo(w * 0.25f, h * 0.32f, w * 0.30f, h * 0.40f)
            moveTo(w * 0.32f, h * 0.24f)
            quadraticTo(w * 0.20f, h * 0.28f, w * 0.22f, h * 0.36f)
        }
        drawPath(path = threadHangPath, color = stringColor, style = Stroke(width = w * 0.015f))

        // 6. Draw Elegant Front Label
        drawRoundRect(
            color = Color(0xFFFFFDF9), // cream label
            topLeft = Offset(w * 0.30f, h * 0.45f),
            size = Size(w * 0.40f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.4f),
            topLeft = Offset(w * 0.32f, h * 0.47f),
            size = Size(w * 0.36f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
            style = Stroke(width = w * 0.01f)
        )
        // Label lines representation
        drawLine(accentColor.copy(alpha = 0.7f), Offset(w * 0.36f, h * 0.52f), Offset(w * 0.64f, h * 0.52f), strokeWidth = w * 0.015f)
        drawLine(accentColor.copy(alpha = 0.7f), Offset(w * 0.40f, h * 0.60f), Offset(w * 0.60f, h * 0.60f), strokeWidth = w * 0.01f)
    }
}

@Composable
fun GheePotDrawing(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Colors
        val clayColor = Color(0xFFD35400) // Rich Terracotta Orange
        val darkClayColor = Color(0xFFA04000)
        val gheeGoldColor = Color(0xFFFFC107) // Rich Granular Ghee Gold
        val lightGheeColor = Color(0xFFFFE082)
        val woodColor = Color(0xFF8D6E63)

        // 1. Draw Wooden Spoon/Ladle sticking out
        val ladlePath = Path().apply {
            moveTo(w * 0.30f, h * 0.10f)
            lineTo(w * 0.35f, h * 0.08f)
            lineTo(w * 0.52f, h * 0.48f)
            lineTo(w * 0.47f, h * 0.50f)
            close()
        }
        drawPath(path = ladlePath, color = woodColor)
        drawCircle(color = woodColor, radius = w * 0.06f, center = Offset(w * 0.325f, h * 0.09f))

        // 2. Draw Clay Pot Body (Curved traditional Matka)
        val potPath = Path().apply {
            // Start at top left rim
            moveTo(w * 0.30f, h * 0.32f)
            // Left rim to shoulder
            quadraticTo(w * 0.22f, h * 0.35f, w * 0.15f, h * 0.50f)
            // Shoulder to bulging body bottom left
            quadraticTo(w * 0.08f, h * 0.70f, w * 0.20f, h * 0.88f)
            // Bottom left to bottom right (flat base)
            lineTo(w * 0.80f, h * 0.88f)
            // Bottom right to bulging body bottom right
            quadraticTo(w * 0.92f, h * 0.70f, w * 0.85f, h * 0.50f)
            // Shoulder to right rim
            quadraticTo(w * 0.78f, h * 0.35f, w * 0.70f, h * 0.32f)
            close()
        }
        drawPath(path = potPath, color = clayColor)

        // Rim border ellipse at top
        drawOval(
            color = darkClayColor,
            topLeft = Offset(w * 0.30f, h * 0.27f),
            size = Size(w * 0.40f, h * 0.10f)
        )

        // Pot opening showing Golden Ghee inside
        drawOval(
            color = gheeGoldColor,
            topLeft = Offset(w * 0.32f, h * 0.29f),
            size = Size(w * 0.36f, h * 0.07f)
        )

        // Pot body shading / texture lines
        // Bottom shade
        drawPath(
            path = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                quadraticTo(w * 0.50f, h * 0.94f, w * 0.80f, h * 0.88f)
                quadraticTo(w * 0.75f, h * 0.82f, w * 0.50f, h * 0.85f)
                quadraticTo(w * 0.25f, h * 0.82f, w * 0.20f, h * 0.88f)
                close()
            },
            color = darkClayColor
        )

        // Traditional Indian painting patterns on clay pot
        // White/cream painted waves across pot center
        val wavePath1 = Path().apply {
            moveTo(w * 0.13f, h * 0.55f)
            quadraticTo(w * 0.30f, h * 0.50f, w * 0.50f, h * 0.58f)
            quadraticTo(w * 0.70f, h * 0.64f, w * 0.87f, h * 0.55f)
        }
        drawPath(
            path = wavePath1,
            color = Color(0xFFFCF9F2),
            style = Stroke(width = w * 0.02f)
        )

        val wavePath2 = Path().apply {
            moveTo(w * 0.10f, h * 0.65f)
            quadraticTo(w * 0.30f, h * 0.60f, w * 0.50f, h * 0.68f)
            quadraticTo(w * 0.70f, h * 0.74f, w * 0.90f, h * 0.65f)
        }
        drawPath(
            path = wavePath2,
            color = gheeGoldColor,
            style = Stroke(width = w * 0.015f)
        )

        // Golden ghee drops/spills on side
        drawCircle(color = gheeGoldColor, radius = w * 0.02f, center = Offset(w * 0.78f, h * 0.44f))
        drawCircle(color = lightGheeColor, radius = w * 0.012f, center = Offset(w * 0.79f, h * 0.49f))
    }
}

@Composable
fun AchaariJar(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sizeVal = w.coerceAtMost(h)
        val leftOffset = (w - sizeVal) / 2f
        val topOffset = (h - sizeVal) / 2f

        val strokeW = sizeVal * 0.05f

        // 1. Top Knob (Lid Handle)
        val knobLeft = leftOffset + sizeVal * 0.42f
        val knobTop = topOffset + sizeVal * 0.05f
        val knobW = sizeVal * 0.16f
        val knobH = sizeVal * 0.11f

        drawOval(
            color = Color(0xFFFEBF50),
            topLeft = Offset(knobLeft, knobTop),
            size = Size(knobW, knobH)
        )
        drawOval(
            color = Color(0xFF0F0F0F),
            topLeft = Offset(knobLeft, knobTop),
            size = Size(knobW, knobH),
            style = Stroke(width = strokeW)
        )

        // 2. Lid Main Body (Curved design from attached logo)
        val lidPath = Path().apply {
            moveTo(leftOffset + sizeVal * 0.12f, topOffset + sizeVal * 0.24f)
            quadraticTo(
                leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.08f,
                leftOffset + sizeVal * 0.88f, topOffset + sizeVal * 0.24f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.94f, topOffset + sizeVal * 0.30f,
                leftOffset + sizeVal * 0.86f, topOffset + sizeVal * 0.35f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.40f,
                leftOffset + sizeVal * 0.14f, topOffset + sizeVal * 0.35f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.06f, topOffset + sizeVal * 0.30f,
                leftOffset + sizeVal * 0.12f, topOffset + sizeVal * 0.24f
            )
            close()
        }
        drawPath(path = lidPath, color = Color(0xFFFEBF50))
        drawPath(path = lidPath, color = Color(0xFF0F0F0F), style = Stroke(width = strokeW))

        // 3. Lid Neck / Connector (black bar)
        drawRect(
            color = Color(0xFF0F0F0F),
            topLeft = Offset(leftOffset + sizeVal * 0.38f, topOffset + sizeVal * 0.34f),
            size = Size(sizeVal * 0.24f, sizeVal * 0.05f)
        )

        // 4. Jar Shoulder / Upper Section (ochre/orange)
        val shoulderPath = Path().apply {
            moveTo(leftOffset + sizeVal * 0.18f, topOffset + sizeVal * 0.37f)
            lineTo(leftOffset + sizeVal * 0.82f, topOffset + sizeVal * 0.37f)
            quadraticTo(
                leftOffset + sizeVal * 0.89f, topOffset + sizeVal * 0.44f,
                leftOffset + sizeVal * 0.85f, topOffset + sizeVal * 0.52f
            )
            lineTo(leftOffset + sizeVal * 0.15f, topOffset + sizeVal * 0.52f)
            quadraticTo(
                leftOffset + sizeVal * 0.11f, topOffset + sizeVal * 0.44f,
                leftOffset + sizeVal * 0.18f, topOffset + sizeVal * 0.37f
            )
            close()
        }
        drawPath(path = shoulderPath, color = Color(0xFFDE8D48))
        drawPath(path = shoulderPath, color = Color(0xFF0F0F0F), style = Stroke(width = strokeW))

        // 5. Jar Main Body (cream/off-white)
        val bodyPath = Path().apply {
            moveTo(leftOffset + sizeVal * 0.15f, topOffset + sizeVal * 0.52f)
            lineTo(leftOffset + sizeVal * 0.85f, topOffset + sizeVal * 0.52f)
            quadraticTo(
                leftOffset + sizeVal * 0.94f, topOffset + sizeVal * 0.68f,
                leftOffset + sizeVal * 0.92f, topOffset + sizeVal * 0.82f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.88f, topOffset + sizeVal * 0.96f,
                leftOffset + sizeVal * 0.74f, topOffset + sizeVal * 0.96f
            )
            lineTo(leftOffset + sizeVal * 0.26f, topOffset + sizeVal * 0.96f)
            quadraticTo(
                leftOffset + sizeVal * 0.12f, topOffset + sizeVal * 0.96f,
                leftOffset + sizeVal * 0.08f, topOffset + sizeVal * 0.82f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.06f, topOffset + sizeVal * 0.68f,
                leftOffset + sizeVal * 0.15f, topOffset + sizeVal * 0.52f
            )
            close()
        }
        drawPath(path = bodyPath, color = Color(0xFFFFFEE9))
        drawPath(path = bodyPath, color = Color(0xFF0F0F0F), style = Stroke(width = strokeW))

        // 6. Emblem ("A" logo) in center of cream body
        val leftPetal = Path().apply {
            moveTo(leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.64f)
            quadraticTo(
                leftOffset + sizeVal * 0.44f, topOffset + sizeVal * 0.72f,
                leftOffset + sizeVal * 0.36f, topOffset + sizeVal * 0.81f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.45f, topOffset + sizeVal * 0.81f,
                leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.72f
            )
            close()
        }
        val rightPetal = Path().apply {
            moveTo(leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.64f)
            quadraticTo(
                leftOffset + sizeVal * 0.56f, topOffset + sizeVal * 0.72f,
                leftOffset + sizeVal * 0.64f, topOffset + sizeVal * 0.81f
            )
            quadraticTo(
                leftOffset + sizeVal * 0.55f, topOffset + sizeVal * 0.81f,
                leftOffset + sizeVal * 0.50f, topOffset + sizeVal * 0.72f
            )
            close()
        }

        drawPath(path = leftPetal, color = Color(0xFFDE8D48))
        drawPath(path = rightPetal, color = Color(0xFFDE8D48))

        // Horizontal cross bar of stylized "A"
        drawRoundRect(
            color = Color(0xFFDE8D48),
            topLeft = Offset(leftOffset + sizeVal * 0.39f, topOffset + sizeVal * 0.71f),
            size = Size(sizeVal * 0.22f, sizeVal * 0.035f),
            cornerRadius = CornerRadius(sizeVal * 0.01f, sizeVal * 0.01f)
        )

        // 7. Hand-drawn bottom highlights (thick cartoon outline reflections)
        val highlightPath = Path().apply {
            moveTo(leftOffset + sizeVal * 0.17f, topOffset + sizeVal * 0.74f)
            quadraticTo(
                leftOffset + sizeVal * 0.16f, topOffset + sizeVal * 0.88f,
                leftOffset + sizeVal * 0.30f, topOffset + sizeVal * 0.91f
            )
        }
        drawPath(path = highlightPath, color = Color(0xFF0F0F0F), style = Stroke(width = strokeW * 0.9f))

        // Tiny bottom-center dash highlights
        drawRoundRect(
            color = Color(0xFF0F0F0F),
            topLeft = Offset(leftOffset + sizeVal * 0.36f, topOffset + sizeVal * 0.90f),
            size = Size(sizeVal * 0.08f, strokeW * 0.9f),
            cornerRadius = CornerRadius(strokeW * 0.4f, strokeW * 0.4f)
        )
        drawRoundRect(
            color = Color(0xFF0F0F0F),
            topLeft = Offset(leftOffset + sizeVal * 0.48f, topOffset + sizeVal * 0.90f),
            size = Size(sizeVal * 0.12f, strokeW * 0.9f),
            cornerRadius = CornerRadius(strokeW * 0.4f, strokeW * 0.4f)
        )
    }
}

@Composable
fun AchaariLogo(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = (w.coerceAtMost(h) / 2f) * 0.95f

            // 1. Gold circular rim
            drawCircle(
                color = Color(0xFFD4AF37), // Gold
                radius = radius,
                center = center
            )

            // 2. Inner Deep Green circle
            drawCircle(
                color = Color(0xFF1B4D3E), // Deep Forest Green
                radius = radius * 0.92f,
                center = center
            )

            // 3. Inner Cream Circle
            drawCircle(
                color = Color(0xFFFFFDF9), // Cream
                radius = radius * 0.70f,
                center = center
            )
        }

        // 4. Stylized official Jar centered in circular frame
        AchaariJar(
            modifier = Modifier
                .fillMaxSize(0.55f)
                .padding(bottom = 2.dp)
        )
    }
}

@Composable
fun AchaariHorizontalLogo(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AchaariJar(
            modifier = Modifier
                .size(54.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "achaari",
                    color = Color(0xFF5A2D12), // Rich Cocoa Brown from logo image
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 24.sp,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Draw TM symbol in a circle
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .border(width = 1.dp, color = Color.Black, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TM",
                        fontSize = 6.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Text(
                text = "BROTHERS",
                color = Color(0xFF141414), // Pure Black from logo image
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                fontSize = 19.sp,
                letterSpacing = 2.sp
            )
            if (showSubtitle) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Traditional Pickles & Pure Vedic Ghee",
                    color = Color(0xFF8D6E63),
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 9.sp,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}

@Composable
fun MangoPickle900gJarDrawing(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // 1. Vector Jar Background and Elements
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Colors
            val jarBorderColor = Color(0x4478909C)
            val lidGoldColor = Color(0xFFC19A43)
            val lidHighlightColor = Color(0xFFE5D38C)
            val lidShadowColor = Color(0xFF8C6D27)
            val labelBeige = Color(0xFFFFFEEB)
            val labelGreen = Color(0xFF4C9F38)
            val pickleDarkColor = Color(0xFF6E3211)
            val mustardOilColor = Color(0xFFE5A922).copy(alpha = 0.8f)

            // --- A. PICKLE CONTENT AT THE BOTTOM ---
            // Filled bottom part of jar
            drawRoundRect(
                color = mustardOilColor,
                topLeft = Offset(w * 0.15f, h * 0.70f),
                size = Size(w * 0.70f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            // Draw some dark pickle chunks
            drawCircle(color = pickleDarkColor, radius = w * 0.08f, center = Offset(w * 0.35f, h * 0.82f))
            drawCircle(color = pickleDarkColor, radius = w * 0.07f, center = Offset(w * 0.55f, h * 0.85f))
            drawCircle(color = pickleDarkColor, radius = w * 0.06f, center = Offset(w * 0.68f, h * 0.80f))
            drawCircle(color = Color(0xFFBD4B2A), radius = w * 0.05f, center = Offset(w * 0.45f, h * 0.77f))

            // Spice dots (Kalonji, fenugreek, mustard seeds)
            drawCircle(color = Color(0xFF1F1209), radius = w * 0.012f, center = Offset(w * 0.28f, h * 0.78f))
            drawCircle(color = Color(0xFFF1C40F), radius = w * 0.010f, center = Offset(w * 0.48f, h * 0.88f))
            drawCircle(color = Color(0xFF1F1209), radius = w * 0.012f, center = Offset(w * 0.62f, h * 0.76f))
            drawCircle(color = Color(0xFFF1C40F), radius = w * 0.010f, center = Offset(w * 0.38f, h * 0.86f))

            // --- B. PICKLE CONTENT AT THE TOP (above label) ---
            drawRoundRect(
                color = mustardOilColor,
                topLeft = Offset(w * 0.22f, h * 0.24f),
                size = Size(w * 0.56f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawCircle(color = pickleDarkColor, radius = w * 0.04f, center = Offset(w * 0.35f, h * 0.28f))
            drawCircle(color = pickleDarkColor, radius = w * 0.045f, center = Offset(w * 0.60f, h * 0.29f))

            // --- C. GLASS JAR OUTLINE ---
            // Glass body
            drawRoundRect(
                color = jarBorderColor,
                topLeft = Offset(w * 0.18f, h * 0.20f),
                size = Size(w * 0.64f, h * 0.74f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = w * 0.025f)
            )

            // Neck ring
            drawRoundRect(
                color = jarBorderColor,
                topLeft = Offset(w * 0.26f, h * 0.16f),
                size = Size(w * 0.48f, h * 0.05f),
                cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
                style = Stroke(width = w * 0.02f)
            )

            // --- D. BRASS GOLD METALLIC LID ---
            // Main gold block
            drawRoundRect(
                color = lidGoldColor,
                topLeft = Offset(w * 0.24f, h * 0.06f),
                size = Size(w * 0.52f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
            // Lid border
            drawRoundRect(
                color = Color(0xFF1A1A1A),
                topLeft = Offset(w * 0.24f, h * 0.06f),
                size = Size(w * 0.52f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                style = Stroke(width = w * 0.015f)
            )
            // Lid highlights/grooves
            drawLine(lidHighlightColor, Offset(w * 0.26f, h * 0.09f), Offset(w * 0.74f, h * 0.09f), strokeWidth = w * 0.012f)
            drawLine(lidShadowColor, Offset(w * 0.26f, h * 0.13f), Offset(w * 0.74f, h * 0.13f), strokeWidth = w * 0.010f)

            // --- E. THE PRODUCT LABEL DESIGN ---
            // Background label rect
            drawRoundRect(
                color = labelBeige,
                topLeft = Offset(w * 0.20f, h * 0.34f),
                size = Size(w * 0.60f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
            )
            // Label border
            drawRoundRect(
                color = Color(0xFF2E5E1E),
                topLeft = Offset(w * 0.20f, h * 0.34f),
                size = Size(w * 0.60f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
                style = Stroke(width = w * 0.01f)
            )

            // Side green banners
            drawRect(
                color = labelGreen,
                topLeft = Offset(w * 0.205f, h * 0.345f),
                size = Size(w * 0.09f, h * 0.37f)
            )
            drawRect(
                color = labelGreen,
                topLeft = Offset(w * 0.705f, h * 0.345f),
                size = Size(w * 0.09f, h * 0.37f)
            )

            // Draw three fresh green raw mangoes in the center
            // Left mango
            drawOval(
                color = Color(0xFF7CB342),
                topLeft = Offset(w * 0.40f, h * 0.52f),
                size = Size(w * 0.10f, h * 0.07f)
            )
            // Right mango
            drawOval(
                color = Color(0xFF689F38),
                topLeft = Offset(w * 0.49f, h * 0.53f),
                size = Size(w * 0.11f, h * 0.07f)
            )
            // Center/top mango
            drawOval(
                color = Color(0xFF8BC34A),
                topLeft = Offset(w * 0.44f, h * 0.49f),
                size = Size(w * 0.11f, h * 0.075f)
            )

            // Draw stem/leaf details for mangoes
            val stemPath = Path().apply {
                moveTo(w * 0.50f, h * 0.49f)
                quadraticTo(w * 0.52f, h * 0.46f, w * 0.54f, h * 0.45f)
            }
            drawPath(stemPath, Color(0xFF33691E), style = Stroke(width = w * 0.008f))

            // Draw small vegetarian green dot in square (Veg symbol)
            drawRect(
                color = Color.White,
                topLeft = Offset(w * 0.64f, h * 0.36f),
                size = Size(w * 0.035f, w * 0.035f)
            )
            drawRect(
                color = Color(0xFF2E7D32),
                topLeft = Offset(w * 0.64f, h * 0.36f),
                size = Size(w * 0.035f, w * 0.035f),
                style = Stroke(width = w * 0.004f)
            )
            drawCircle(
                color = Color(0xFF2E7D32),
                radius = w * 0.009f,
                center = Offset(w * 0.6575f, h * 0.36f + w * 0.0175f)
            )
        }

        // Overlay Text components for sharp typography
        Column(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .fillMaxHeight(0.38f)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Achaari Brothers Logo Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .border(width = 0.5.dp, color = Color(0xFFDE8D48), shape = CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ACHAARI BROTHERS",
                        color = Color(0xFF1A1A1A),
                        fontWeight = FontWeight.Black,
                        fontSize = 5.5.sp,
                        letterSpacing = 0.2.sp
                    )
                }
            }

            // Product Name Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((-2).dp)
            ) {
                Text(
                    text = "Mango",
                    color = Color(0xFF2E5E1E),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "PICKLE",
                    color = Color(0xFF2E5E1E),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp)) // Spacer for the mango vector graphic

            // Hindi Text and Weight Label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = "आम का अचार",
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.Bold,
                    fontSize = 5.5.sp
                )
                Text(
                    text = "Net Wt: 900g",
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 6.sp
                )
            }
        }
    }
}

