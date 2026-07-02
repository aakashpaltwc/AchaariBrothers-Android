package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.animation.core.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image



/**
 * 1. Brand Color Palette (Theme-Aware Color System)
 * Adheres to section 14 (Dark Mode Strategy) of Design_System.md.
 */
object AchaariDesign {
    @Composable
    fun primaryColor(): Color = MaterialTheme.colorScheme.primary

    @Composable
    fun secondaryColor(): Color = MaterialTheme.colorScheme.secondary

    @Composable
    fun darkBrown(): Color = MaterialTheme.colorScheme.onBackground

    @Composable
    fun darkBrownContrast(): Color = MaterialTheme.colorScheme.background

    @Composable
    fun background(): Color = MaterialTheme.colorScheme.background

    @Composable
    fun surface(): Color = MaterialTheme.colorScheme.surface

    @Composable
    fun border(): Color = MaterialTheme.colorScheme.outline

    @Composable
    fun alertRed(): Color = 
        if (isSystemInDarkTheme()) Color(0xFFE74C3C) else Color(0xFF962D22) // Hot Chili Red

    @Composable
    fun successGreen(): Color = MaterialTheme.colorScheme.tertiary // Basil Curry Leaf Green
}

/**
 * 2. Typography System
 * Adheres strictly to section 2.1 of Design_System.md.
 */
object AchaariTypography {
    val brandTitle: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = AchaariDesign.darkBrown()
        )

    val screenHeader: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = AchaariDesign.darkBrown()
        )

    val componentHeading: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = AchaariDesign.darkBrown()
        )

    val bodyPrimary: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = AchaariDesign.darkBrown().copy(alpha = 0.85f)
        )

    val indicator: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp,
            color = AchaariDesign.darkBrown()
        )

    val metadata: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = AchaariDesign.darkBrown().copy(alpha = 0.6f)
        )
}

/**
 * 3. Spacing System (8dp Grid)
 * Adheres strictly to section 3 of Design_System.md.
 */
object AchaariSpacing {
    val None = 0.dp
    val Micro = 4.dp
    val Compact = 8.dp
    val Standard = 16.dp
    val Generous = 24.dp
    val Display = 32.dp
}

/**
 * 4. Corner Radius (Shapes)
 * Adheres strictly to section 4 of Design_System.md.
 */
object AchaariShapes {
    val ExtraSmall = RoundedCornerShape(4.dp)
    val Small = RoundedCornerShape(8.dp)
    val Medium = RoundedCornerShape(12.dp)
    val Large = RoundedCornerShape(16.dp)
    val ExtraLarge = RoundedCornerShape(28.dp)
}

/**
 * 5. Elevation Tokens
 * Adheres strictly to section 5 of Design_System.md.
 */
object AchaariElevation {
    val Level0 = 0.dp
    val Level1 = 1.dp
    val Level2 = 3.dp
    val Level3 = 6.dp
    val Level4 = 8.dp
}

/**
 * 6. Brand Icon Wrapper
 */
@Composable
fun AchaariIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = AchaariDesign.darkBrown()
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

/**
 * 7. Reusable Buttons
 * Adheres strictly to section 6 of Design_System.md.
 */
@Composable
fun AchaariPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "primary_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp) // Minimum Touch Target Spacing
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = AchaariDesign.primaryColor(),
            contentColor = Color.White,
            disabledContainerColor = AchaariDesign.primaryColor().copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AchaariSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "secondary_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = AchaariDesign.secondaryColor(),
            contentColor = AchaariDesign.darkBrown(),
            disabledContainerColor = AchaariDesign.secondaryColor().copy(alpha = 0.38f),
            disabledContentColor = AchaariDesign.darkBrown().copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AchaariDesign.darkBrown()
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = AchaariDesign.darkBrown(),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AchaariOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "outline_button"
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (enabled) AchaariDesign.border() else AchaariDesign.border().copy(alpha = 0.38f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AchaariDesign.darkBrown()
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AchaariDesign.darkBrown()
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = AchaariDesign.darkBrown(),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AchaariTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = AchaariDesign.primaryColor(),
    testTag: String = "text_button"
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = AchaariTypography.indicator,
            color = if (enabled) color else color.copy(alpha = 0.38f),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AchaariIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    tint: Color = AchaariDesign.primaryColor(),
    containerColor: Color = Color.Transparent,
    testTag: String = "icon_button"
) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(48.dp)
            .testTag(testTag),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = containerColor,
            contentColor = tint,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = tint.copy(alpha = 0.38f)
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun AchaariLoadingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = true,
    enabled: Boolean = true,
    testTag: String = "loading_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = AchaariDesign.primaryColor(),
            contentColor = Color.White,
            disabledContainerColor = AchaariDesign.primaryColor().copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AchaariDisabledButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "disabled_button"
) {
    AchaariPrimaryButton(
        text = text,
        onClick = {},
        enabled = false,
        modifier = modifier,
        icon = icon,
        testTag = testTag
    )
}

@Composable
fun AchaariDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "danger_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = AchaariDesign.alertRed(),
            contentColor = Color.White,
            disabledContainerColor = AchaariDesign.alertRed().copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AchaariSuccessButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "success_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = AchaariShapes.ExtraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = AchaariDesign.successGreen(),
            contentColor = Color.White,
            disabledContainerColor = AchaariDesign.successGreen().copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = AchaariSpacing.Generous, vertical = AchaariSpacing.Compact)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


/**
 * 8. Reusable Cards
 * Adheres strictly to section 7 of Design_System.md.
 */
@Composable
fun AchaariElevatedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .shadow(AchaariElevation.Level2, AchaariShapes.Medium)
            .clip(AchaariShapes.Medium)
            .clickable(onClick = onClick)
            .border(1.dp, AchaariDesign.border(), AchaariShapes.Medium)
            .background(AchaariDesign.surface())
    } else {
        modifier
            .shadow(AchaariElevation.Level2, AchaariShapes.Medium)
            .border(1.dp, AchaariDesign.border(), AchaariShapes.Medium)
            .background(AchaariDesign.surface(), AchaariShapes.Medium)
    }

    Column(
        modifier = cardModifier.padding(AchaariSpacing.Standard)
    ) {
        content()
    }
}

@Composable
fun AchaariOutlinedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(AchaariShapes.Medium)
            .clickable(onClick = onClick)
            .border(1.5.dp, AchaariDesign.border(), AchaariShapes.Medium)
            .background(AchaariDesign.surface())
    } else {
        modifier
            .border(1.5.dp, AchaariDesign.border(), AchaariShapes.Medium)
            .background(AchaariDesign.surface(), AchaariShapes.Medium)
    }

    Column(
        modifier = cardModifier.padding(AchaariSpacing.Standard)
    ) {
        content()
    }
}

@Composable
fun AchaariDottedCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0xFFBD4B2A),
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundColor = AchaariDesign.surface()

    Box(
        modifier = modifier
            .heightIn(min = 80.dp)
            .drawBehind {
                val w = size.width
                val h = size.height
                val radius = 12.dp.toPx()

                // Draw solid background with coupon cutouts
                val path = Path().apply {
                    // Start Top Left (after cutout)
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    
                    // Right Cutout (Semicircle pointing inside card)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = w - radius,
                            top = h / 2f - radius,
                            right = w + radius,
                            bottom = h / 2f + radius
                        ),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false
                    )

                    lineTo(w, h)
                    lineTo(0f, h)

                    // Left Cutout (Semicircle pointing inside card)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = -radius,
                            top = h / 2f - radius,
                            right = radius,
                            bottom = h / 2f + radius
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false
                    )
                    close()
                }

                drawPath(path = path, color = backgroundColor)

                // Draw Dashed Border along the paths
                val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                drawPath(
                    path = path,
                    color = borderColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = dashPathEffect
                    )
                )

                // Divider dots across the cutout line
                val dividerX = w * 0.3f // Place dotted partition
                val totalSteps = (h / 15f).toInt()
                for (i in 0..totalSteps) {
                    if (i % 2 == 0) {
                        drawCircle(
                            color = borderColor.copy(alpha = 0.4f),
                            radius = 3f,
                            center = Offset(dividerX, i * 15f)
                        )
                    }
                }
            }
            .padding(horizontal = AchaariSpacing.Standard, vertical = AchaariSpacing.Compact)
    ) {
        content()
    }
}

/**
 * 9. Reusable Chips
 * Adheres strictly to section 8.1 of Design_System.md.
 */
@Composable
fun AchaariChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "choice_chip"
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp) // Accessibility guideline touch target
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = AchaariShapes.Small,
        color = if (selected) AchaariDesign.primaryColor() else AchaariDesign.surface(),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AchaariDesign.primaryColor() else AchaariDesign.border()
        ),
        tonalElevation = if (selected) AchaariElevation.Level0 else AchaariElevation.Level1
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AchaariSpacing.Standard, vertical = AchaariSpacing.Compact),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(AchaariSpacing.Micro))
            }
            Text(
                text = text,
                style = AchaariTypography.indicator,
                color = if (selected) Color.White else AchaariDesign.darkBrown(),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

/**
 * Reusable, high-end category chip featuring beautiful transition animations,
 * high-contrast selection colors, adaptive category icons, and local counts.
 * Complies with Section 8 of Design_System.md.
 */
@Composable
fun AchaariCategoryChip(
    category: String,
    isSelected: Boolean,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "category_chip"
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "chipScale"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFFFFDF9),
        animationSpec = tween(durationMillis = 300),
        label = "chipBg"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color(0xFF5D4037),
        animationSpec = tween(durationMillis = 300),
        label = "chipText"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE0D9D0),
        animationSpec = tween(durationMillis = 300),
        label = "chipBorder"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp) // Accessibility-compliant 48dp touch target height
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("${testTag}_${category.lowercase()}"),
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Category Icon/Drawing
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                when (category) {
                    "All" -> Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                    "Pickles" -> PickleJarDrawing(
                        modifier = Modifier.size(22.dp),
                        accentColor = if (isSelected) Color(0xFFFFD54F) else Color(0xFFBD4B2A)
                    )
                    "Ghee" -> GheePotDrawing(
                        modifier = Modifier.size(22.dp)
                    )
                    "Jaggery" -> Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (isSelected) Color(0xFFFFD54F) else Color(0xFFE65100)
                    )
                    "Vinegar" -> Icon(
                        imageVector = Icons.Default.Opacity,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (isSelected) Color(0xFFFFD54F) else Color(0xFF00796B)
                    )
                    else -> Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Category Text
            Text(
                text = category,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Count Badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.25f) 
                        else Color(0xFFBD4B2A).copy(alpha = 0.08f)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color(0xFFBD4B2A)
                )
            }
        }
    }
}

/**
 * 10. Tags & Badges
 * Adheres strictly to section 8.2 of Design_System.md.
 */
@Composable
fun AchaariTag(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(backgroundColor, AchaariShapes.ExtraSmall)
            .padding(horizontal = AchaariSpacing.Compact, vertical = AchaariSpacing.Micro)
    ) {
        Text(
            text = text,
            style = AchaariTypography.metadata,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AchaariSpiceBadge(
    level: SpiceLevel,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, chilis, label) = when (level) {
        SpiceLevel.MILD -> Quadruple(
            Color(0xFFFEF9E7), 
            Color(0xFF7D6608), 
            "🌶️", 
            "Mild"
        )
        SpiceLevel.HOT -> Quadruple(
            Color(0xFFFDF2E9), 
            Color(0xFFBD4B2A), 
            "🌶️🌶️", 
            "Hot"
        )
        SpiceLevel.EXTRA_HOT -> Quadruple(
            Color(0xFFFDEDEC), 
            Color(0xFF962D22), 
            "🌶️🌶️🌶️", 
            "Extra Hot"
        )
    }

    Row(
        modifier = modifier
            .background(bgColor, AchaariShapes.ExtraSmall)
            .border(0.5.dp, textColor.copy(alpha = 0.3f), AchaariShapes.ExtraSmall)
            .padding(horizontal = AchaariSpacing.Compact, vertical = AchaariSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = chilis,
            style = AchaariTypography.metadata,
            fontSize = 8.sp,
            modifier = Modifier.padding(end = AchaariSpacing.Micro)
        )
        Text(
            text = label,
            style = AchaariTypography.metadata,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

enum class SpiceLevel {
    MILD, HOT, EXTRA_HOT
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * 11. Custom Text Fields
 * Adheres strictly to section 6 of Design_System.md.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchaariTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    testTag: String = "text_field"
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag(testTag),
            label = { Text(label, style = AchaariTypography.bodyPrimary) },
            placeholder = { Text(placeholder, style = AchaariTypography.bodyPrimary, color = AchaariDesign.darkBrown().copy(alpha = 0.5f)) },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (isError) AchaariDesign.alertRed() else AchaariDesign.primaryColor()
                    )
                }
            },
            trailingIcon = trailingIcon,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
            shape = AchaariShapes.Small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AchaariDesign.primaryColor(),
                unfocusedBorderColor = AchaariDesign.border(),
                errorBorderColor = AchaariDesign.alertRed(),
                focusedLabelColor = AchaariDesign.primaryColor(),
                unfocusedLabelColor = AchaariDesign.darkBrown().copy(alpha = 0.7f),
                focusedContainerColor = AchaariDesign.surface(),
                unfocusedContainerColor = AchaariDesign.surface(),
                errorContainerColor = AchaariDesign.surface()
            )
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = AchaariDesign.alertRed(),
                style = AchaariTypography.metadata,
                modifier = Modifier.padding(start = AchaariSpacing.Compact, top = AchaariSpacing.Micro)
            )
        }
    }
}

@Composable
fun MicIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        
        // Microphone body (rounded rect)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.35f, h * 0.15f),
            size = Size(w * 0.3f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
            style = Stroke(width = 2.dp.toPx())
        )
        
        // Microphone grill line
        drawLine(
            color = tint,
            start = Offset(w * 0.35f, h * 0.3f),
            end = Offset(w * 0.65f, h * 0.3f),
            strokeWidth = 2.dp.toPx()
        )
        
        // Microphone stand (U-shape)
        val uPath = Path().apply {
            moveTo(w * 0.25f, h * 0.35f)
            lineTo(w * 0.25f, h * 0.5f)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                    left = w * 0.25f,
                    top = h * 0.35f,
                    right = w * 0.75f,
                    bottom = h * 0.65f
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            lineTo(w * 0.75f, h * 0.35f)
        }
        drawPath(
            path = uPath,
            color = tint,
            style = Stroke(width = 2.dp.toPx())
        )
        
        // Stand base
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.65f),
            end = Offset(w * 0.5f, h * 0.85f),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.3f, h * 0.85f),
            end = Offset(w * 0.7f, h * 0.85f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun HistoryIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        
        // Clock circle
        drawCircle(
            color = tint,
            radius = w * 0.4f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 2.dp.toPx())
        )
        
        // Clock hands
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.5f),
            end = Offset(w * 0.5f, h * 0.25f),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.5f),
            end = Offset(w * 0.7f, h * 0.5f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

/**
 * 12. Search Bar Component
 * Adheres strictly to section 9.2 of Design_System.md.
 * Upgraded to support custom voice search, focus animations, clear action, and recent searches popup.
 */
@Composable
fun AchaariSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search traditional pickles...",
    onClear: () -> Unit = {},
    recentSearches: List<String> = emptyList(),
    onRecentSearchSelect: (String) -> Unit = {},
    onClearRecentSearches: (() -> Unit)? = null,
    onVoiceSearchClick: (() -> Unit)? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    testTag: String = "search_bar"
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    // Focus Animations
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            AchaariDesign.surface().copy(alpha = 0.98f)
        } else {
            AchaariDesign.surface()
        },
        animationSpec = tween(durationMillis = 200),
        label = "containerColor"
    )
    val searchIconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "searchIconScale"
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (isFocused) AchaariElevation.Level2 else AchaariElevation.Level0,
        animationSpec = tween(durationMillis = 200),
        label = "shadowElevation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(shadowElevation, AchaariShapes.Small)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .onFocusChanged { 
                    isFocused = it.isFocused
                    onFocusChanged(it.isFocused)
                }
                .testTag(testTag),
            placeholder = { 
                Text(
                    text = placeholder,
                    style = AchaariTypography.bodyPrimary,
                    color = AchaariDesign.darkBrown().copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (isFocused) AchaariDesign.primaryColor() else AchaariDesign.darkBrown().copy(alpha = 0.6f),
                    modifier = Modifier.scale(searchIconScale)
                )
            },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onQueryChange("")
                                onClear()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = AchaariDesign.darkBrown().copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    
                    if (onVoiceSearchClick != null) {
                        IconButton(
                            onClick = onVoiceSearchClick,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isFocused) AchaariDesign.primaryColor().copy(alpha = 0.08f) else Color.Transparent,
                                    CircleShape
                                )
                                .testTag("voice_search_button")
                        ) {
                            MicIcon(
                                tint = if (isFocused) AchaariDesign.primaryColor() else AchaariDesign.darkBrown().copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            },
            singleLine = true,
            shape = AchaariShapes.Small,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AchaariDesign.primaryColor(),
                unfocusedBorderColor = AchaariDesign.border(),
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor
            )
        )

        // Recent Search Dropdown Popup
        if (isFocused && recentSearches.isNotEmpty()) {
            Popup(
                alignment = Alignment.BottomStart,
                onDismissRequest = { isFocused = false },
                properties = PopupProperties(focusable = false)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .shadow(AchaariElevation.Level3, AchaariShapes.Medium)
                        .border(1.dp, AchaariDesign.border(), AchaariShapes.Medium),
                    colors = CardDefaults.cardColors(
                        containerColor = AchaariDesign.surface()
                    ),
                    shape = AchaariShapes.Medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AchaariSpacing.Standard)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECENT SEARCHES",
                                style = AchaariTypography.metadata,
                                color = AchaariDesign.secondaryColor(),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            if (onClearRecentSearches != null) {
                                Text(
                                    text = "Clear All",
                                    style = AchaariTypography.metadata,
                                    color = AchaariDesign.primaryColor(),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { onClearRecentSearches() }
                                        .padding(4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AchaariSpacing.Compact))

                        recentSearches.take(5).forEach { term ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onQueryChange(term)
                                        onRecentSearchSelect(term)
                                        focusManager.clearFocus()
                                    }
                                    .padding(vertical = AchaariSpacing.Compact),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HistoryIcon(
                                    tint = AchaariDesign.darkBrown().copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(AchaariSpacing.Standard))
                                Text(
                                    text = term,
                                    style = AchaariTypography.bodyPrimary,
                                    color = AchaariDesign.darkBrown(),
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Select search term",
                                    tint = AchaariDesign.darkBrown().copy(alpha = 0.3f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 13. Quantity Selector Component
 */
@Composable
fun AchaariQuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minQuantity: Int = 1,
    maxQuantity: Int = 99,
    testTag: String = "quantity_selector"
) {
    Row(
        modifier = modifier
            .border(1.dp, AchaariDesign.border(), AchaariShapes.ExtraLarge)
            .background(AchaariDesign.surface(), AchaariShapes.ExtraLarge)
            .height(48.dp) // Minimum Touch Target Spacing
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (quantity > minQuantity) onQuantityChange(quantity - 1) },
            enabled = quantity > minQuantity,
            modifier = Modifier.size(48.dp)
        ) {
            Text(
                text = "−",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (quantity > minQuantity) AchaariDesign.primaryColor() else AchaariDesign.darkBrown().copy(alpha = 0.3f)
            )
        }

        AnimatedContent(
            targetState = quantity
        ) { targetCount ->
            Text(
                text = targetCount.toString(),
                style = AchaariTypography.componentHeading,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 24.dp)
            )
        }

        IconButton(
            onClick = { if (quantity < maxQuantity) onQuantityChange(quantity + 1) },
            enabled = quantity < maxQuantity,
            modifier = Modifier.size(48.dp)
        ) {
            Text(
                text = "+",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (quantity < maxQuantity) AchaariDesign.primaryColor() else AchaariDesign.darkBrown().copy(alpha = 0.3f)
            )
        }
    }
}

/**
 * 14. Rating Component
 */
@Composable
fun AchaariRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    reviewCount: Int? = null,
    starSize: Dp = 16.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row {
            for (i in 1..5) {
                val icon = if (i <= rating.toInt()) Icons.Filled.Star else Icons.Outlined.Star
                val tint = if (i <= rating.toInt()) Color(0xFFFFB300) else AchaariDesign.darkBrown().copy(alpha = 0.2f)
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(starSize),
                    tint = tint
                )
            }
        }
        Text(
            text = String.format("%.1f", rating),
            style = AchaariTypography.metadata,
            color = AchaariDesign.darkBrown(),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = AchaariSpacing.Micro)
        )
        if (reviewCount != null) {
            Text(
                text = "($reviewCount reviews)",
                style = AchaariTypography.metadata,
                color = AchaariDesign.darkBrown().copy(alpha = 0.5f),
                modifier = Modifier.padding(start = AchaariSpacing.Micro)
            )
        }
    }
}

/**
 * 15. Price Component
 */
@Composable
fun AchaariPriceText(
    price: Double,
    modifier: Modifier = Modifier,
    originalPrice: Double? = null,
    currencySymbol: String = "₹"
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AchaariSpacing.Compact)
    ) {
        Text(
            text = "$currencySymbol${price.toInt()}",
            style = AchaariTypography.componentHeading,
            color = AchaariDesign.primaryColor(),
            fontWeight = FontWeight.Bold
        )
        if (originalPrice != null && originalPrice > price) {
            Text(
                text = "$currencySymbol${originalPrice.toInt()}",
                style = AchaariTypography.bodyPrimary,
                color = AchaariDesign.darkBrown().copy(alpha = 0.4f),
                textDecoration = TextDecoration.LineThrough
            )
        }
    }
}

/**
 * 16. Empty State Component
 */
@Composable
fun AchaariEmptyState(
    title: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    testTag: String = "empty_state"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AchaariSpacing.Generous)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(AchaariDesign.primaryColor().copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = AchaariDesign.primaryColor()
            )
        }

        Spacer(modifier = Modifier.height(AchaariSpacing.Generous))

        Text(
            text = title,
            style = AchaariTypography.componentHeading,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(AchaariSpacing.Compact))

        Text(
            text = description,
            style = AchaariTypography.bodyPrimary,
            color = AchaariDesign.darkBrown().copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(AchaariSpacing.Generous))
            AchaariPrimaryButton(
                text = actionText,
                onClick = onActionClick
            )
        }
    }
}

/**
 * 17. Loading State Component
 */
@Composable
fun AchaariLoadingView(
    modifier: Modifier = Modifier,
    caption: String = "Loading traditional goodness..."
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AchaariDesign.background().copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AchaariSpacing.Standard)
        ) {
            CircularProgressIndicator(
                color = AchaariDesign.primaryColor(),
                strokeWidth = 3.5.dp
            )
            Text(
                text = caption,
                style = AchaariTypography.bodyPrimary,
                color = AchaariDesign.darkBrown(),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * 18. Error State Component
 */
@Composable
fun AchaariErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "error_view"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AchaariSpacing.Generous)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠️",
            fontSize = 36.sp,
            modifier = Modifier.padding(bottom = AchaariSpacing.Standard)
        )
        Text(
            text = "Oops! Something went wrong",
            style = AchaariTypography.componentHeading,
            fontWeight = FontWeight.Bold,
            color = AchaariDesign.alertRed()
        )
        Spacer(modifier = Modifier.height(AchaariSpacing.Compact))
        Text(
            text = message,
            style = AchaariTypography.bodyPrimary,
            color = AchaariDesign.darkBrown().copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AchaariSpacing.Generous))
        AchaariOutlineButton(
            text = "Retry Action",
            onClick = onRetry
        )
    }
}

/**
 * 19. Custom Dialog Component
 * Adheres strictly to section 10.1 of Design_System.md.
 */
@Composable
fun AchaariAlertDialog(
    title: String,
    description: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    icon: ImageVector? = null,
    properties: DialogProperties = DialogProperties()
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = properties
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = AchaariShapes.Large, // 16.dp corner radius
            color = AchaariDesign.surface(),
            tonalElevation = AchaariElevation.Level3
        ) {
            Column(
                modifier = Modifier.padding(AchaariSpacing.Generous)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(AchaariDesign.primaryColor().copy(alpha = 0.08f), CircleShape)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = AchaariDesign.primaryColor(),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(AchaariSpacing.Standard))
                }

                Text(
                    text = title,
                    style = AchaariTypography.screenHeader,
                    fontSize = 20.sp,
                    textAlign = if (icon != null) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(AchaariSpacing.Compact))

                Text(
                    text = description,
                    style = AchaariTypography.bodyPrimary,
                    color = AchaariDesign.darkBrown().copy(alpha = 0.7f),
                    textAlign = if (icon != null) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(AchaariSpacing.Generous))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (dismissText != null) {
                        AchaariTextButton(
                            text = dismissText,
                            onClick = onDismiss,
                            color = AchaariDesign.darkBrown().copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.width(AchaariSpacing.Compact))
                    }
                    AchaariPrimaryButton(
                        text = confirmText,
                        onClick = onConfirm
                    )
                }
            }
        }
    }
}

/**
 * 20. Bottom Sheet Component
 * Adheres strictly to section 10.2 of Design_System.md.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchaariBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), // Extra Large Bottom Sheet container
        containerColor = AchaariDesign.surface(),
        tonalElevation = AchaariElevation.Level4,
        dragHandle = {
            // Soft grey visual drag handle (40dp x 4dp)
            Box(
                modifier = Modifier
                    .padding(vertical = AchaariSpacing.Standard)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        color = AchaariDesign.darkBrown().copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = AchaariSpacing.Standard, end = AchaariSpacing.Standard, bottom = AchaariSpacing.Generous),
            content = content
        )
    }
}

/**
 * 21. Custom Snackbar Component
 */
@Composable
fun AchaariSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(AchaariSpacing.Standard),
        shape = AchaariShapes.Small,
        colors = CardDefaults.cardColors(
            containerColor = AchaariDesign.darkBrown()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = AchaariElevation.Level3)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AchaariSpacing.Standard, vertical = AchaariSpacing.Compact),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = snackbarData.visuals.message,
                style = AchaariTypography.bodyPrimary,
                color = AchaariDesign.darkBrownContrast(),
                modifier = Modifier.weight(1f)
            )
            
            snackbarData.visuals.actionLabel?.let { label ->
                TextButton(
                    onClick = { snackbarData.performAction() },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AchaariDesign.primaryColor()
                    )
                ) {
                    Text(
                        text = label,
                        style = AchaariTypography.indicator,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Reusable data structure for promotional campaigns
 */
data class AchaariPromoCampaign(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String = "SPECIAL OFFER",
    val ctaText: String = "Shop Now",
    val primaryColor: Color = Color(0xFFBD4B2A),
    val imageUrl: String? = null,
    val imageResId: Int? = null,
    val drawingType: String? = null, // "pickle", "ghee", "mango_jar"
    val code: String? = null,
    val onClick: () -> Unit
)

/**
 * Highly polished, reusable promotional campaign banner with auto-sliding,
 * manual swiping, smooth page transition indicator, gradient overlay, CTA action, and image loading.
 */
@Composable
fun AchaariPromoBannerPager(
    campaigns: List<AchaariPromoCampaign>,
    modifier: Modifier = Modifier,
    autoScrollDelayMs: Long = 4000L,
    height: Dp = 168.dp
) {
    if (campaigns.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { campaigns.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    // Auto sliding coroutine
    LaunchedEffect(isDragged, campaigns) {
        if (!isDragged) {
            while (true) {
                kotlinx.coroutines.delay(autoScrollDelayMs)
                if (campaigns.size > 1) {
                    val nextPage = (pagerState.currentPage + 1) % campaigns.size
                    pagerState.animateScrollToPage(nextPage)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            shape = AchaariShapes.Large,
            elevation = CardDefaults.cardElevation(defaultElevation = AchaariElevation.Level2)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val campaign = campaigns[page]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    campaign.primaryColor,
                                    campaign.primaryColor.copy(alpha = 0.85f),
                                    Color(0xFF3E2723)
                                )
                            )
                        )
                        .clickable { campaign.onClick() }
                ) {
                    // Image or Custom Drawing Background
                    if (!campaign.imageUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = campaign.imageUrl,
                            contentDescription = campaign.title,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(140.dp)
                                .align(Alignment.CenterEnd)
                                .alpha(0.35f),
                            contentScale = ContentScale.Crop
                        )
                    } else if (campaign.imageResId != null) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = campaign.imageResId),
                            contentDescription = campaign.title,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(140.dp)
                                .align(Alignment.CenterEnd)
                                .alpha(0.35f),
                            contentScale = ContentScale.Crop
                        )
                    } else if (!campaign.drawingType.isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(120.dp)
                                .align(Alignment.CenterEnd)
                                .padding(end = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when (campaign.drawingType) {
                                "pickle" -> PickleJarDrawing(modifier = Modifier.size(90.dp), accentColor = Color(0xFFFFD54F))
                                "ghee" -> GheePotDrawing(modifier = Modifier.size(90.dp))
                                "mango_jar" -> MangoPickle900gJarDrawing(modifier = Modifier.size(95.dp))
                                else -> PickleJarDrawing(modifier = Modifier.size(90.dp))
                            }
                        }
                    }

                    // Elegant gradient scrim overlay to guarantee text readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        campaign.primaryColor,
                                        campaign.primaryColor.copy(alpha = 0.9f),
                                        Color.Transparent
                                    ),
                                    startX = 0f,
                                    endX = 400f
                                )
                            )
                    )

                    // Text Details + CTA button layout
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1.3f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Badge Tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFFFD54F))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = campaign.tag.uppercase(),
                                    color = Color(0xFF3E2723),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            // Title
                            Text(
                                text = campaign.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            // Subtitle
                            Text(
                                text = campaign.subtitle,
                                color = Color(0xFFFFE0B2),
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            if (!campaign.code.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Code: ${campaign.code}",
                                    color = Color(0xFFFFD54F),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // CTA Button Column
                        Column(
                            modifier = Modifier
                                .weight(0.7f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Button(
                                onClick = { campaign.onClick() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFD54F),
                                    contentColor = Color(0xFF3E2723)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 32.dp)
                                    .testTag("promo_cta_${campaign.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = campaign.ctaText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Indicator Dots (Page Indicator)
        if (campaigns.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                campaigns.forEachIndexed { index, _ ->
                    val isSelected = index == pagerState.currentPage
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 16.dp else 6.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dotWidth"
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (isSelected) 1.0f else 0.4f,
                        animationSpec = tween(150),
                        label = "dotAlpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(width = width, height = 6.dp)
                            .clip(CircleShape)
                            .background(
                                color = Color(0xFFBD4B2A).copy(alpha = alpha)
                            )
                    )
                }
            }
        }
    }
}

