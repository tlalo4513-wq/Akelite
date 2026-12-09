package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CollarType
import com.example.data.model.CrestId
import com.example.data.model.DorsalFontStyle
import com.example.data.model.JerseyCut
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyPattern
import com.example.data.model.JerseyViewSide
import com.example.data.model.LogoPlacement
import com.example.data.model.SleevePatch
import com.example.data.model.SleeveTrimType
import com.example.data.model.SponsorStyle
import com.example.data.model.SportCategory
import com.example.data.model.toComposeColor
import com.example.ui.theme.InterFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.roundToInt

@Composable
fun InteractiveJerseyStage(
    design: JerseyDesign,
    viewSide: JerseyViewSide,
    onToggleSide: () -> Unit,
    modifier: Modifier = Modifier,
    enableSwipe: Boolean = true
) {
    var dragDelta by remember { mutableFloatStateOf(0f) }

    val swipeModifier = if (enableSwipe) {
        Modifier.pointerInput(viewSide) {
            detectHorizontalDragGestures(
                onDragStart = { dragDelta = 0f },
                onHorizontalDrag = { _, dragAmount -> dragDelta += dragAmount },
                onDragEnd = {
                    if (kotlin.math.abs(dragDelta) > 48f) {
                        onToggleSide()
                    }
                    dragDelta = 0f
                }
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(swipeModifier),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = viewSide,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMedium))
            },
            label = "jersey_side_transition"
        ) { side ->
            JerseyVectorCanvas(
                design = design,
                side = side,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun JerseyVectorCanvas(
    design: JerseyDesign,
    side: JerseyViewSide,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawJerseyGarment(
                design = design,
                side = side,
                textMeasurer = textMeasurer
            )
        }

        // Overlay custom uploaded logo from Android Photo Picker when selected on FRONT view
        if (side == JerseyViewSide.FRONT &&
            design.crestId == CrestId.CUSTOM &&
            !design.customLogoUri.isNullOrBlank()
        ) {
            val metrics = remember(widthPx, heightPx, design.cut) {
                computeGarmentMetrics(widthPx, heightPx, design.cut)
            }
            val baseLogoSizePx = metrics.torsoWidth * 0.165f * design.logoScale
            val center = when (design.logoPlacement) {
                LogoPlacement.LEFT_CHEST -> Offset(
                    metrics.centerX + metrics.torsoWidth * 0.21f,
                    metrics.topY + metrics.torsoHeight * 0.27f
                )
                LogoPlacement.CENTER_CHEST -> Offset(
                    metrics.centerX,
                    metrics.topY + metrics.torsoHeight * 0.25f
                )
                LogoPlacement.LEFT_SLEEVE -> Offset(
                    metrics.centerX + metrics.torsoWidth * 0.67f,
                    metrics.topY + metrics.torsoHeight * 0.23f
                )
                LogoPlacement.RIGHT_SLEEVE -> Offset(
                    metrics.centerX - metrics.torsoWidth * 0.67f,
                    metrics.topY + metrics.torsoHeight * 0.23f
                )
            }
            val logoSizeDp = with(density) { baseLogoSizePx.toDp() }
            AsyncImage(
                model = Uri.parse(design.customLogoUri),
                contentDescription = "Logotipo personalizado",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (center.x - baseLogoSizePx / 2f).roundToInt(),
                            (center.y - baseLogoSizePx / 2f).roundToInt()
                        )
                    }
                    .size(logoSizeDp)
                    .clip(RoundedCornerShape(6.dp))
            )
        }
    }
}

private data class GarmentMetrics(
    val centerX: Float,
    val topY: Float,
    val torsoWidth: Float,
    val torsoHeight: Float,
    val waistHalfWidth: Float,
    val shoulderHalfWidth: Float,
    val sleeveEndXOffset: Float,
    val sleeveDropY: Float,
    val collarHalfWidth: Float
)

private fun computeGarmentMetrics(
    canvasWidth: Float,
    canvasHeight: Float,
    cut: JerseyCut
): GarmentMetrics {
    val unit = minOf(canvasWidth * 0.92f, canvasHeight * 0.95f)
    val torsoHeight = unit * 0.80f
    val torsoWidth = unit * 0.48f
    val centerX = canvasWidth / 2f
    val topY = (canvasHeight - torsoHeight) / 2f + unit * 0.02f
    val waistFactor = if (cut == JerseyCut.SLIM_PLAYER) 0.44f else 0.49f
    return GarmentMetrics(
        centerX = centerX,
        topY = topY,
        torsoWidth = torsoWidth,
        torsoHeight = torsoHeight,
        waistHalfWidth = torsoWidth * waistFactor,
        shoulderHalfWidth = torsoWidth * 0.50f,
        sleeveEndXOffset = torsoWidth * 0.89f,
        sleeveDropY = torsoHeight * 0.34f,
        collarHalfWidth = torsoWidth * 0.185f
    )
}

private fun DrawScope.drawJerseyGarment(
    design: JerseyDesign,
    side: JerseyViewSide,
    textMeasurer: TextMeasurer
) {
    val m = computeGarmentMetrics(size.width, size.height, design.cut)
    val baseColor = design.baseColorHex.toComposeColor()
    val detailColor = design.detailColorHex.toComposeColor()
    val collarColor = design.collarColorHex.toComposeColor()
    val cuffColor = design.cuffColorHex.toComposeColor()

    // Soft studio drop shadow beneath garment
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(m.centerX, m.topY + m.torsoHeight * 1.03f),
            radius = m.torsoWidth * 0.72f
        ),
        topLeft = Offset(m.centerX - m.torsoWidth * 0.65f, m.topY + m.torsoHeight * 0.97f),
        size = Size(m.torsoWidth * 1.3f, m.torsoHeight * 0.11f)
    )

    val garmentPath = buildGarmentPath(m, design.collar, side)
    val leftSleevePath = buildSleevePath(m, isLeft = true)
    val rightSleevePath = buildSleevePath(m, isLeft = false)
    val bodyPath = buildTorsoPath(m, design.collar, side)

    // 1. Base Fill + Pattern Clipped inside Garment Silhouette
    clipPath(garmentPath) {
        drawRect(color = baseColor)
        drawPatternOverlay(
            m = m,
            pattern = design.pattern,
            baseColor = baseColor,
            detailColor = detailColor,
            category = design.category
        )

        // Subtle textile micro-weave texture (piqué / aero carbon)
        val weaveColor = if (baseColor.luminance() > 0.5f) {
            Color.Black.copy(alpha = 0.032f)
        } else {
            Color.White.copy(alpha = 0.035f)
        }
        val step = (m.torsoWidth * 0.028f).coerceAtLeast(5f)
        var y = m.topY
        while (y < m.topY + m.torsoHeight) {
            drawLine(
                color = weaveColor,
                start = Offset(m.centerX - m.sleeveEndXOffset, y),
                end = Offset(m.centerX + m.sleeveEndXOffset, y),
                strokeWidth = 0.8f
            )
            y += step
        }

        // Ambient 3D studio shading (shoulder highlight & side contour depth)
        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black.copy(alpha = 0.20f),
                    0.18f to Color.Black.copy(alpha = 0.04f),
                    0.50f to Color.White.copy(alpha = 0.07f),
                    0.82f to Color.Black.copy(alpha = 0.04f),
                    1.0f to Color.Black.copy(alpha = 0.20f)
                ),
                startX = m.centerX - m.sleeveEndXOffset,
                endX = m.centerX + m.sleeveEndXOffset
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.06f),
                    0.45f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.14f)
                ),
                startY = m.topY,
                endY = m.topY + m.torsoHeight
            )
        )

        // Sleeve Trim / Cuffs / Piping
        drawSleeveTrims(m, design.sleeveTrim, cuffColor)
    }

    // 2. Minimalist Tailored Seams & Outer 1px Contour
    val contourColor = if (baseColor.luminance() > 0.65f) {
        Color.Black.copy(alpha = 0.20f)
    } else {
        Color.White.copy(alpha = 0.18f)
    }
    val seamColor = if (baseColor.luminance() > 0.5f) {
        Color.Black.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.15f)
    }

    // Garment border
    drawPath(
        path = garmentPath,
        color = contourColor,
        style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Armhole / Raglan seams
    val seamStroke = Stroke(
        width = 1.1f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
    )
    if (design.category == SportCategory.F1) {
        // Raglan aerodynamic seam from collar to underarm
        drawLine(
            color = seamColor,
            start = Offset(m.centerX - m.collarHalfWidth * 1.15f, m.topY + m.torsoHeight * 0.02f),
            end = Offset(m.centerX - m.shoulderHalfWidth * 0.94f, m.topY + m.sleeveDropY * 0.88f),
            strokeWidth = 1.3f
        )
        drawLine(
            color = seamColor,
            start = Offset(m.centerX + m.collarHalfWidth * 1.15f, m.topY + m.torsoHeight * 0.02f),
            end = Offset(m.centerX + m.shoulderHalfWidth * 0.94f, m.topY + m.sleeveDropY * 0.88f),
            strokeWidth = 1.3f
        )
    } else {
        drawPath(
            path = Path().apply {
                moveTo(m.centerX - m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
                quadraticTo(
                    m.centerX - m.shoulderHalfWidth * 0.88f,
                    m.topY + m.sleeveDropY * 0.55f,
                    m.centerX - m.shoulderHalfWidth * 0.94f,
                    m.topY + m.sleeveDropY * 0.88f
                )
            },
            color = seamColor,
            style = seamStroke
        )
        drawPath(
            path = Path().apply {
                moveTo(m.centerX + m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
                quadraticTo(
                    m.centerX + m.shoulderHalfWidth * 0.88f,
                    m.topY + m.sleeveDropY * 0.55f,
                    m.centerX + m.shoulderHalfWidth * 0.94f,
                    m.topY + m.sleeveDropY * 0.88f
                )
            },
            color = seamColor,
            style = seamStroke
        )
    }

    // Bottom hem stitch
    drawLine(
        color = seamColor,
        start = Offset(m.centerX - m.waistHalfWidth * 0.97f, m.topY + m.torsoHeight * 0.965f),
        end = Offset(m.centerX + m.waistHalfWidth * 0.97f, m.topY + m.torsoHeight * 0.965f),
        strokeWidth = 1.0f
    )

    // 3. Collar Details
    drawCollar(m, design.collar, collarColor, detailColor, side)

    // 4. Front or Back Content
    val inkOnBase = if (baseColor.luminance() > 0.52f) Color(0xFF121212) else Color(0xFFFAFAFA)

    if (side == JerseyViewSide.FRONT) {
        // Crest (built-in vector emblems)
        if (design.crestId != CrestId.NONE && design.crestId != CrestId.CUSTOM) {
            val crestCenter = when (design.logoPlacement) {
                LogoPlacement.LEFT_CHEST -> Offset(
                    m.centerX + m.torsoWidth * 0.21f,
                    m.topY + m.torsoHeight * 0.27f
                )
                LogoPlacement.CENTER_CHEST -> Offset(
                    m.centerX,
                    m.topY + m.torsoHeight * 0.25f
                )
                LogoPlacement.LEFT_SLEEVE -> Offset(
                    m.centerX + m.torsoWidth * 0.67f,
                    m.topY + m.torsoHeight * 0.23f
                )
                LogoPlacement.RIGHT_SLEEVE -> Offset(
                    m.centerX - m.torsoWidth * 0.67f,
                    m.topY + m.torsoHeight * 0.23f
                )
            }
            val crestRadius = m.torsoWidth * 0.072f * design.logoScale
            drawVectorCrest(
                crestId = design.crestId,
                center = crestCenter,
                radius = crestRadius,
                primary = detailColor,
                secondary = inkOnBase,
                accent = collarColor
            )
        }

        // Atelier discreet monogram on opposite chest if crest is on left chest
        if (design.logoPlacement == LogoPlacement.LEFT_CHEST) {
            val makerText = if (design.category == SportCategory.F1) "AK//F1" else "AK"
            val makerStyle = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (m.torsoWidth * 0.036f / density).sp,
                letterSpacing = 1.5.sp,
                color = inkOnBase.copy(alpha = 0.85f)
            )
            val makerLayout = textMeasurer.measure(makerText, makerStyle)
            drawText(
                textLayoutResult = makerLayout,
                topLeft = Offset(
                    m.centerX - m.torsoWidth * 0.22f - makerLayout.size.width / 2f,
                    m.topY + m.torsoHeight * 0.265f - makerLayout.size.height / 2f
                )
            )
        }

        // Sponsor Wordmark
        if (design.sponsorStyle != SponsorStyle.NONE && design.sponsorText.isNotBlank()) {
            val sponsorY = if (design.logoPlacement == LogoPlacement.CENTER_CHEST) {
                m.topY + m.torsoHeight * 0.47f
            } else {
                m.topY + m.torsoHeight * 0.44f
            }
            val sponsorFontSize = (m.torsoWidth * 0.074f / density).sp
            val sponsorStyle = if (design.sponsorStyle == SponsorStyle.TELEMETRY) {
                TextStyle(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = sponsorFontSize,
                    letterSpacing = 2.8.sp,
                    color = inkOnBase.copy(alpha = 0.92f)
                )
            } else {
                TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = sponsorFontSize,
                    letterSpacing = 3.5.sp,
                    color = inkOnBase.copy(alpha = 0.90f)
                )
            }
            val layout = textMeasurer.measure(design.sponsorText.uppercase(), sponsorStyle)
            if (design.sponsorStyle == SponsorStyle.TELEMETRY) {
                val padX = m.torsoWidth * 0.045f
                val padY = m.torsoHeight * 0.015f
                drawRoundRect(
                    color = inkOnBase.copy(alpha = 0.10f),
                    topLeft = Offset(
                        m.centerX - layout.size.width / 2f - padX,
                        sponsorY - layout.size.height / 2f - padY
                    ),
                    size = Size(layout.size.width + padX * 2, layout.size.height + padY * 2),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = inkOnBase.copy(alpha = 0.45f),
                    topLeft = Offset(
                        m.centerX - layout.size.width / 2f - padX,
                        sponsorY - layout.size.height / 2f - padY
                    ),
                    size = Size(layout.size.width + padX * 2, layout.size.height + padY * 2),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.2f)
                )
            }
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    m.centerX - layout.size.width / 2f,
                    sponsorY - layout.size.height / 2f
                )
            )
        }

        // Optional Sleeve Patch
        drawSleevePatchBadge(
            m = m,
            patch = design.sleevePatch,
            inkColor = inkOnBase,
            accentColor = detailColor
        )
    } else {
        // BACK VIEW: Neck Atelier Mark + Player Name + Dorsal Number + Spine Vent (for F1 / Slim)
        if (design.category == SportCategory.F1 || design.cut == JerseyCut.SLIM_PLAYER) {
            drawLine(
                color = inkOnBase.copy(alpha = 0.14f),
                start = Offset(m.centerX, m.topY + m.torsoHeight * 0.11f),
                end = Offset(m.centerX, m.topY + m.torsoHeight * 0.17f),
                strokeWidth = 3.0f,
                cap = StrokeCap.Round
            )
        }

        // Player / Driver Name
        val cleanName = design.playerName.trim().uppercase()
        if (cleanName.isNotEmpty()) {
            val nameFontSize = when {
                cleanName.length >= 11 -> (m.torsoWidth * 0.068f / density).sp
                cleanName.length >= 8 -> (m.torsoWidth * 0.078f / density).sp
                else -> (m.torsoWidth * 0.088f / density).sp
            }
            val nameStyle = TextStyle(
                fontFamily = when (design.dorsalFont) {
                    DorsalFontStyle.CLASSIC -> PlusJakartaSansFamily
                    DorsalFontStyle.F1_TECHNICAL -> SpaceGroteskFamily
                    DorsalFontStyle.MODERN_GEOMETRIC -> InterFamily
                },
                fontWeight = FontWeight.Bold,
                fontSize = nameFontSize,
                letterSpacing = 3.2.sp,
                color = inkOnBase.copy(alpha = 0.94f)
            )
            val nameLayout = textMeasurer.measure(cleanName, nameStyle)
            drawText(
                textLayoutResult = nameLayout,
                topLeft = Offset(
                    m.centerX - nameLayout.size.width / 2f,
                    m.topY + m.torsoHeight * 0.22f
                )
            )
        }

        // Dorsal Number (0-99)
        val cleanNumber = design.playerNumber.trim()
        if (cleanNumber.isNotEmpty()) {
            val numberFontSize = (m.torsoWidth * 0.36f / density).sp
            val numberStyle = TextStyle(
                fontFamily = when (design.dorsalFont) {
                    DorsalFontStyle.CLASSIC -> PlusJakartaSansFamily
                    DorsalFontStyle.F1_TECHNICAL -> SpaceGroteskFamily
                    DorsalFontStyle.MODERN_GEOMETRIC -> InterFamily
                },
                fontWeight = FontWeight.Bold,
                fontSize = numberFontSize,
                letterSpacing = (-1.5).sp,
                color = inkOnBase.copy(alpha = 0.95f)
            )
            val numLayout = textMeasurer.measure(cleanNumber, numberStyle)
            drawText(
                textLayoutResult = numLayout,
                topLeft = Offset(
                    m.centerX - numLayout.size.width / 2f,
                    m.topY + m.torsoHeight * 0.31f
                )
            )
            // Subtle architectural pinstripe underline below F1 numbers
            if (design.dorsalFont == DorsalFontStyle.F1_TECHNICAL) {
                drawLine(
                    color = detailColor.copy(alpha = 0.85f),
                    start = Offset(m.centerX - m.torsoWidth * 0.14f, m.topY + m.torsoHeight * 0.64f),
                    end = Offset(m.centerX + m.torsoWidth * 0.14f, m.topY + m.torsoHeight * 0.64f),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // Keep unused path refs clean if needed
    leftSleevePath.isEmpty
    rightSleevePath.isEmpty
    bodyPath.isEmpty
}

private fun buildGarmentPath(m: GarmentMetrics, collar: CollarType, side: JerseyViewSide): Path {
    val neckDrop = when {
        side == JerseyViewSide.BACK -> m.torsoHeight * 0.045f
        collar == CollarType.V_NECK -> m.torsoHeight * 0.115f
        collar == CollarType.F1_TECHNICAL -> m.torsoHeight * 0.06f
        else -> m.torsoHeight * 0.085f
    }

    return Path().apply {
        // Start left neck shoulder point
        moveTo(m.centerX - m.collarHalfWidth, m.topY)
        // Neckline curve
        if (side == JerseyViewSide.FRONT && collar == CollarType.V_NECK) {
            lineTo(m.centerX, m.topY + neckDrop)
            lineTo(m.centerX + m.collarHalfWidth, m.topY)
        } else {
            quadraticTo(
                m.centerX,
                m.topY + neckDrop,
                m.centerX + m.collarHalfWidth,
                m.topY
            )
        }
        // Right shoulder slope
        lineTo(m.centerX + m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
        // Right sleeve outer edge
        lineTo(m.centerX + m.sleeveEndXOffset, m.topY + m.torsoHeight * 0.25f)
        // Right sleeve cuff
        lineTo(m.centerX + m.sleeveEndXOffset * 0.86f, m.topY + m.sleeveDropY)
        // Right underarm curve
        lineTo(m.centerX + m.shoulderHalfWidth * 0.94f, m.topY + m.sleeveDropY * 0.88f)
        // Right torso side taper
        quadraticTo(
            m.centerX + m.waistHalfWidth * 0.95f,
            m.topY + m.torsoHeight * 0.62f,
            m.centerX + m.waistHalfWidth,
            m.topY + m.torsoHeight
        )
        // Bottom hem
        quadraticTo(
            m.centerX,
            m.topY + m.torsoHeight * 1.015f,
            m.centerX - m.waistHalfWidth,
            m.topY + m.torsoHeight
        )
        // Left torso side taper
        quadraticTo(
            m.centerX - m.waistHalfWidth * 0.95f,
            m.topY + m.torsoHeight * 0.62f,
            m.centerX - m.shoulderHalfWidth * 0.94f,
            m.topY + m.sleeveDropY * 0.88f
        )
        // Left sleeve underarm & cuff
        lineTo(m.centerX - m.sleeveEndXOffset * 0.86f, m.topY + m.sleeveDropY)
        lineTo(m.centerX - m.sleeveEndXOffset, m.topY + m.torsoHeight * 0.25f)
        lineTo(m.centerX - m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
        close()
    }
}

private fun buildSleevePath(m: GarmentMetrics, isLeft: Boolean): Path = Path().apply {
    val dir = if (isLeft) -1f else 1f
    moveTo(m.centerX + dir * m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
    lineTo(m.centerX + dir * m.sleeveEndXOffset, m.topY + m.torsoHeight * 0.25f)
    lineTo(m.centerX + dir * m.sleeveEndXOffset * 0.86f, m.topY + m.sleeveDropY)
    lineTo(m.centerX + dir * m.shoulderHalfWidth * 0.94f, m.topY + m.sleeveDropY * 0.88f)
    close()
}

private fun buildTorsoPath(m: GarmentMetrics, collar: CollarType, side: JerseyViewSide): Path = Path().apply {
    moveTo(m.centerX - m.collarHalfWidth, m.topY)
    lineTo(m.centerX + m.collarHalfWidth, m.topY)
    lineTo(m.centerX + m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
    lineTo(m.centerX + m.waistHalfWidth, m.topY + m.torsoHeight)
    lineTo(m.centerX - m.waistHalfWidth, m.topY + m.torsoHeight)
    lineTo(m.centerX - m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.065f)
    close()
    collar.ordinal
    side.ordinal
}

private fun DrawScope.drawPatternOverlay(
    m: GarmentMetrics,
    pattern: JerseyPattern,
    baseColor: Color,
    detailColor: Color,
    category: SportCategory
) {
    when (pattern) {
        JerseyPattern.SOLID -> {
            // Ultra subtle tonal shoulder highlight only
            drawLine(
                color = detailColor.copy(alpha = 0.22f),
                start = Offset(m.centerX - m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.07f),
                end = Offset(m.centerX - m.collarHalfWidth, m.topY + 2f),
                strokeWidth = 3f
            )
            drawLine(
                color = detailColor.copy(alpha = 0.22f),
                start = Offset(m.centerX + m.shoulderHalfWidth, m.topY + m.torsoHeight * 0.07f),
                end = Offset(m.centerX + m.collarHalfWidth, m.topY + 2f),
                strokeWidth = 3f
            )
        }
        JerseyPattern.SUBTLE_STRIPES -> {
            val stripeWidth = m.torsoWidth * 0.065f
            val count = 7
            val totalSpan = m.torsoWidth * 0.88f
            val gap = totalSpan / (count - 1)
            val startX = m.centerX - totalSpan / 2f
            for (i in 0 until count) {
                val x = startX + i * gap
                drawRect(
                    color = detailColor.copy(alpha = if (i % 2 == 0) 0.16f else 0.06f),
                    topLeft = Offset(x - stripeWidth / 2f, m.topY),
                    size = Size(stripeWidth, m.torsoHeight * 1.05f)
                )
            }
        }
        JerseyPattern.SOFT_GRADIENT -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to baseColor,
                        0.55f to baseColor,
                        1.0f to detailColor.copy(alpha = 0.65f)
                    ),
                    startY = m.topY,
                    endY = m.topY + m.torsoHeight
                )
            )
        }
        JerseyPattern.HALF_AND_HALF -> {
            drawRect(
                color = detailColor,
                topLeft = Offset(m.centerX, m.topY - 10f),
                size = Size(m.sleeveEndXOffset + 40f, m.torsoHeight + 40f)
            )
        }
        JerseyPattern.CHEVRON -> {
            val chevronY = m.topY + m.torsoHeight * 0.30f
            val bandHeight = m.torsoHeight * 0.11f
            val chevronPath = Path().apply {
                moveTo(m.centerX - m.sleeveEndXOffset, chevronY - m.torsoHeight * 0.08f)
                lineTo(m.centerX, chevronY + m.torsoHeight * 0.09f)
                lineTo(m.centerX + m.sleeveEndXOffset, chevronY - m.torsoHeight * 0.08f)
                lineTo(m.centerX + m.sleeveEndXOffset, chevronY - m.torsoHeight * 0.08f + bandHeight)
                lineTo(m.centerX, chevronY + m.torsoHeight * 0.09f + bandHeight)
                lineTo(m.centerX - m.sleeveEndXOffset, chevronY - m.torsoHeight * 0.08f + bandHeight)
                close()
            }
            drawPath(path = chevronPath, color = detailColor.copy(alpha = 0.90f))
        }
        JerseyPattern.F1_AERO_PANELS -> {
            // Left & right side aerodynamic panels
            val sidePanelWidth = m.torsoWidth * 0.16f
            val leftPanel = Path().apply {
                moveTo(m.centerX - m.shoulderHalfWidth * 0.96f, m.topY + m.sleeveDropY * 0.85f)
                quadraticTo(
                    m.centerX - m.waistHalfWidth * 0.68f,
                    m.topY + m.torsoHeight * 0.62f,
                    m.centerX - m.waistHalfWidth * 0.72f,
                    m.topY + m.torsoHeight
                )
                lineTo(m.centerX - m.waistHalfWidth - 15f, m.topY + m.torsoHeight)
                lineTo(m.centerX - m.shoulderHalfWidth - 15f, m.topY + m.sleeveDropY * 0.85f)
                close()
            }
            val rightPanel = Path().apply {
                moveTo(m.centerX + m.shoulderHalfWidth * 0.96f, m.topY + m.sleeveDropY * 0.85f)
                quadraticTo(
                    m.centerX + m.waistHalfWidth * 0.68f,
                    m.topY + m.torsoHeight * 0.62f,
                    m.centerX + m.waistHalfWidth * 0.72f,
                    m.topY + m.torsoHeight
                )
                lineTo(m.centerX + m.waistHalfWidth + 15f, m.topY + m.torsoHeight)
                lineTo(m.centerX + m.shoulderHalfWidth + 15f, m.topY + m.sleeveDropY * 0.85f)
                close()
            }
            drawPath(leftPanel, color = detailColor.copy(alpha = 0.85f))
            drawPath(rightPanel, color = detailColor.copy(alpha = 0.85f))

            // Fine aerodynamic shoulder stripe
            val shoulderStripe = Path().apply {
                moveTo(m.centerX - m.collarHalfWidth * 1.1f, m.topY + m.torsoHeight * 0.015f)
                lineTo(m.centerX - m.sleeveEndXOffset * 0.92f, m.topY + m.torsoHeight * 0.25f)
                lineTo(m.centerX - m.sleeveEndXOffset * 0.88f, m.topY + m.torsoHeight * 0.29f)
                lineTo(m.centerX - m.collarHalfWidth * 1.25f, m.topY + m.torsoHeight * 0.045f)
                close()
            }
            val shoulderStripeRight = Path().apply {
                moveTo(m.centerX + m.collarHalfWidth * 1.1f, m.topY + m.torsoHeight * 0.015f)
                lineTo(m.centerX + m.sleeveEndXOffset * 0.92f, m.topY + m.torsoHeight * 0.25f)
                lineTo(m.centerX + m.sleeveEndXOffset * 0.88f, m.topY + m.torsoHeight * 0.29f)
                lineTo(m.centerX + m.collarHalfWidth * 1.25f, m.topY + m.torsoHeight * 0.045f)
                close()
            }
            drawPath(shoulderStripe, color = detailColor)
            drawPath(shoulderStripeRight, color = detailColor)
            sidePanelWidth.toString()
            category.ordinal
        }
    }
}

private fun DrawScope.drawSleeveTrims(
    m: GarmentMetrics,
    trim: SleeveTrimType,
    cuffColor: Color
) {
    if (trim == SleeveTrimType.MINIMAL) return
    val thickness = if (trim == SleeveTrimType.CONTRAST_CUFF) m.torsoWidth * 0.055f else m.torsoWidth * 0.024f
    val inset = if (trim == SleeveTrimType.PIPING) m.torsoWidth * 0.025f else 0f

    // Left cuff band
    drawLine(
        color = cuffColor,
        start = Offset(m.centerX - m.sleeveEndXOffset + inset, m.topY + m.torsoHeight * 0.245f),
        end = Offset(m.centerX - m.sleeveEndXOffset * 0.86f + inset, m.topY + m.sleeveDropY),
        strokeWidth = thickness,
        cap = StrokeCap.Butt
    )
    // Right cuff band
    drawLine(
        color = cuffColor,
        start = Offset(m.centerX + m.sleeveEndXOffset - inset, m.topY + m.torsoHeight * 0.245f),
        end = Offset(m.centerX + m.sleeveEndXOffset * 0.86f - inset, m.topY + m.sleeveDropY),
        strokeWidth = thickness,
        cap = StrokeCap.Butt
    )
}

private fun DrawScope.drawCollar(
    m: GarmentMetrics,
    collar: CollarType,
    collarColor: Color,
    detailColor: Color,
    side: JerseyViewSide
) {
    val neckDrop = when {
        side == JerseyViewSide.BACK -> m.torsoHeight * 0.045f
        collar == CollarType.V_NECK -> m.torsoHeight * 0.115f
        collar == CollarType.F1_TECHNICAL -> m.torsoHeight * 0.06f
        else -> m.torsoHeight * 0.085f
    }

    // Inner neck cavity shadow
    val cavityPath = Path().apply {
        moveTo(m.centerX - m.collarHalfWidth, m.topY)
        quadraticTo(m.centerX, m.topY - m.torsoHeight * 0.025f, m.centerX + m.collarHalfWidth, m.topY)
        if (side == JerseyViewSide.FRONT && collar == CollarType.V_NECK) {
            lineTo(m.centerX, m.topY + neckDrop)
        } else {
            quadraticTo(m.centerX, m.topY + neckDrop, m.centerX - m.collarHalfWidth, m.topY)
        }
        close()
    }
    drawPath(cavityPath, color = Color(0xFF0E0E10).copy(alpha = 0.72f))

    val bandWidth = m.torsoWidth * 0.036f
    when {
        side == JerseyViewSide.BACK || collar == CollarType.CREW -> {
            val arc = Path().apply {
                moveTo(m.centerX - m.collarHalfWidth, m.topY)
                quadraticTo(m.centerX, m.topY + neckDrop, m.centerX + m.collarHalfWidth, m.topY)
            }
            drawPath(arc, color = collarColor, style = Stroke(width = bandWidth, cap = StrokeCap.Round))
        }
        collar == CollarType.V_NECK -> {
            val vPath = Path().apply {
                moveTo(m.centerX - m.collarHalfWidth, m.topY)
                lineTo(m.centerX, m.topY + neckDrop)
                lineTo(m.centerX + m.collarHalfWidth, m.topY)
            }
            drawPath(
                vPath,
                color = collarColor,
                style = Stroke(width = bandWidth, cap = StrokeCap.Round, join = StrokeJoin.Miter)
            )
        }
        collar == CollarType.POLO -> {
            // Placket
            val placketWidth = m.torsoWidth * 0.055f
            val placketHeight = m.torsoHeight * 0.115f
            drawRoundRect(
                color = collarColor,
                topLeft = Offset(m.centerX - placketWidth / 2f, m.topY + neckDrop * 0.7f),
                size = Size(placketWidth, placketHeight),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Two minimalist collar flaps
            val leftFlap = Path().apply {
                moveTo(m.centerX - m.collarHalfWidth * 1.12f, m.topY - m.torsoHeight * 0.01f)
                lineTo(m.centerX - m.collarHalfWidth * 0.18f, m.topY + neckDrop * 1.05f)
                lineTo(m.centerX - m.collarHalfWidth * 0.65f, m.topY + neckDrop * 1.32f)
                lineTo(m.centerX - m.collarHalfWidth * 1.35f, m.topY + m.torsoHeight * 0.055f)
                close()
            }
            val rightFlap = Path().apply {
                moveTo(m.centerX + m.collarHalfWidth * 1.12f, m.topY - m.torsoHeight * 0.01f)
                lineTo(m.centerX + m.collarHalfWidth * 0.18f, m.topY + neckDrop * 1.05f)
                lineTo(m.centerX + m.collarHalfWidth * 0.65f, m.topY + neckDrop * 1.32f)
                lineTo(m.centerX + m.collarHalfWidth * 1.35f, m.topY + m.torsoHeight * 0.055f)
                close()
            }
            drawPath(leftFlap, color = collarColor)
            drawPath(rightFlap, color = collarColor)
        }
        collar == CollarType.F1_TECHNICAL -> {
            // Mandarin aerodynamic collar + subtle vertical micro-zip
            val mandarin = Path().apply {
                moveTo(m.centerX - m.collarHalfWidth * 1.04f, m.topY - m.torsoHeight * 0.025f)
                quadraticTo(
                    m.centerX,
                    m.topY + neckDrop * 0.72f,
                    m.centerX + m.collarHalfWidth * 1.04f,
                    m.topY - m.torsoHeight * 0.025f
                )
                lineTo(m.centerX + m.collarHalfWidth * 1.08f, m.topY + neckDrop * 0.36f)
                quadraticTo(
                    m.centerX,
                    m.topY + neckDrop * 1.15f,
                    m.centerX - m.collarHalfWidth * 1.08f,
                    m.topY + neckDrop * 0.36f
                )
                close()
            }
            drawPath(mandarin, color = collarColor)
            // Technical micro-zip seam
            drawLine(
                color = detailColor.copy(alpha = 0.85f),
                start = Offset(m.centerX, m.topY + neckDrop * 0.82f),
                end = Offset(m.centerX, m.topY + neckDrop * 1.95f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawVectorCrest(
    crestId: CrestId,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val shieldFill = if (primary == secondary) accent else primary
    val shieldStroke = secondary.copy(alpha = 0.90f)

    when (crestId) {
        CrestId.ATELIER_FC, CrestId.NORDIC_CLUB -> {
            // Classic minimalist shield with architectural vertical divide
            val shield = Path().apply {
                moveTo(center.x - radius * 0.82f, center.y - radius * 0.95f)
                lineTo(center.x + radius * 0.82f, center.y - radius * 0.95f)
                lineTo(center.x + radius * 0.82f, center.y + radius * 0.15f)
                quadraticTo(
                    center.x + radius * 0.72f,
                    center.y + radius * 0.82f,
                    center.x,
                    center.y + radius * 1.08f
                )
                quadraticTo(
                    center.x - radius * 0.72f,
                    center.y + radius * 0.82f,
                    center.x - radius * 0.82f,
                    center.y + radius * 0.15f
                )
                close()
            }
            drawPath(shield, color = shieldFill)
            drawPath(shield, color = shieldStroke, style = Stroke(width = 1.6f))
            if (crestId == CrestId.ATELIER_FC) {
                drawLine(
                    color = shieldStroke,
                    start = Offset(center.x, center.y - radius * 0.72f),
                    end = Offset(center.x, center.y + radius * 0.78f),
                    strokeWidth = 1.8f
                )
                drawCircle(
                    color = shieldStroke,
                    radius = radius * 0.25f,
                    center = Offset(center.x, center.y - radius * 0.15f),
                    style = Stroke(width = 1.5f)
                )
            } else {
                drawLine(
                    color = shieldStroke,
                    start = Offset(center.x - radius * 0.55f, center.y - radius * 0.15f),
                    end = Offset(center.x + radius * 0.55f, center.y - radius * 0.15f),
                    strokeWidth = 1.8f
                )
            }
        }
        CrestId.CROWN_ATHLETIC, CrestId.OLYMPIA_HERITAGE -> {
            // Circular heritage crest with inner geometric ring
            drawCircle(color = shieldFill, radius = radius * 0.92f, center = center)
            drawCircle(
                color = shieldStroke,
                radius = radius * 0.92f,
                center = center,
                style = Stroke(width = 1.6f)
            )
            drawCircle(
                color = shieldStroke.copy(alpha = 0.6f),
                radius = radius * 0.58f,
                center = center,
                style = Stroke(width = 1.1f)
            )
            if (crestId == CrestId.CROWN_ATHLETIC) {
                val crown = Path().apply {
                    moveTo(center.x - radius * 0.36f, center.y + radius * 0.18f)
                    lineTo(center.x - radius * 0.42f, center.y - radius * 0.24f)
                    lineTo(center.x - radius * 0.14f, center.y + radius * 0.02f)
                    lineTo(center.x, center.y - radius * 0.32f)
                    lineTo(center.x + radius * 0.14f, center.y + radius * 0.02f)
                    lineTo(center.x + radius * 0.42f, center.y - radius * 0.24f)
                    lineTo(center.x + radius * 0.36f, center.y + radius * 0.18f)
                    close()
                }
                drawPath(crown, color = shieldStroke)
            } else {
                val diamond = Path().apply {
                    moveTo(center.x, center.y - radius * 0.38f)
                    lineTo(center.x + radius * 0.32f, center.y)
                    lineTo(center.x, center.y + radius * 0.38f)
                    lineTo(center.x - radius * 0.32f, center.y)
                    close()
                }
                drawPath(diamond, color = shieldStroke, style = Stroke(width = 1.8f))
            }
        }
        CrestId.SCUDERIA_ROSSO, CrestId.BRITISH_RACING -> {
            // Tall angular F1 scuderia escutcheon
            val escutcheon = Path().apply {
                moveTo(center.x - radius * 0.72f, center.y - radius * 0.98f)
                lineTo(center.x + radius * 0.72f, center.y - radius * 0.98f)
                lineTo(center.x + radius * 0.72f, center.y + radius * 0.35f)
                lineTo(center.x, center.y + radius * 1.05f)
                lineTo(center.x - radius * 0.72f, center.y + radius * 0.35f)
                close()
            }
            drawPath(escutcheon, color = shieldFill)
            drawPath(escutcheon, color = shieldStroke, style = Stroke(width = 1.6f))
            // Diagonal racing slash
            drawLine(
                color = shieldStroke,
                start = Offset(center.x - radius * 0.46f, center.y + radius * 0.28f),
                end = Offset(center.x + radius * 0.46f, center.y - radius * 0.56f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }
        CrestId.APEX_MOTORSPORT, CrestId.CARBON_DYNAMICS -> {
            // Aerodynamic winged chevron emblem
            val wing = Path().apply {
                moveTo(center.x - radius * 1.05f, center.y - radius * 0.42f)
                lineTo(center.x + radius * 1.05f, center.y - radius * 0.42f)
                lineTo(center.x + radius * 0.65f, center.y + radius * 0.48f)
                lineTo(center.x - radius * 0.65f, center.y + radius * 0.48f)
                close()
            }
            drawPath(wing, color = shieldFill)
            drawPath(wing, color = shieldStroke, style = Stroke(width = 1.5f))
            val innerChevron = Path().apply {
                moveTo(center.x - radius * 0.48f, center.y - radius * 0.12f)
                lineTo(center.x, center.y + radius * 0.22f)
                lineTo(center.x + radius * 0.48f, center.y - radius * 0.12f)
            }
            drawPath(innerChevron, color = shieldStroke, style = Stroke(width = 2.2f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawSleevePatchBadge(
    m: GarmentMetrics,
    patch: SleevePatch,
    inkColor: Color,
    accentColor: Color
) {
    if (patch == SleevePatch.NONE) return
    val center = Offset(
        m.centerX + m.torsoWidth * 0.68f,
        m.topY + m.torsoHeight * 0.22f
    )
    val r = m.torsoWidth * 0.042f
    when (patch) {
        SleevePatch.HERITAGE_STAR -> {
            drawCircle(color = accentColor, radius = r, center = center)
            drawCircle(
                color = inkColor.copy(alpha = 0.85f),
                radius = r,
                center = center,
                style = Stroke(width = 1.2f)
            )
            drawCircle(color = inkColor, radius = r * 0.35f, center = center)
        }
        SleevePatch.F1_APEX_FIN -> {
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(center.x - r * 1.1f, center.y - r * 0.7f),
                size = Size(r * 2.2f, r * 1.4f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawLine(
                color = inkColor,
                start = Offset(center.x - r * 0.6f, center.y),
                end = Offset(center.x + r * 0.6f, center.y),
                strokeWidth = 1.8f
            )
        }
        SleevePatch.NONE -> Unit
    }
}
