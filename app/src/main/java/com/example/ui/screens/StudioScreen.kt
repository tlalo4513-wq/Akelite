package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AtelierCatalog
import com.example.data.model.CollarType
import com.example.data.model.ColorTarget
import com.example.data.model.CrestId
import com.example.data.model.DorsalFontStyle
import com.example.data.model.JerseyCut
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyPattern
import com.example.data.model.JerseySize
import com.example.data.model.JerseyViewSide
import com.example.data.model.LogoPlacement
import com.example.data.model.SleevePatch
import com.example.data.model.SleeveTrimType
import com.example.data.model.SponsorStyle
import com.example.data.model.SportCategory
import com.example.data.model.toComposeColor
import com.example.ui.CustomizerSection
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.CategoryPillSelector
import com.example.ui.components.EditorialChip
import com.example.ui.components.InteractiveJerseyStage
import com.example.ui.theme.LocalAtelierColors

@Composable
fun StudioScreen(
    design: JerseyDesign,
    viewSide: JerseyViewSide,
    activeSection: CustomizerSection,
    selectedColorTarget: ColorTarget,
    isCustomizerExpanded: Boolean,
    isExporting: Boolean,
    onSelectCategory: (SportCategory) -> Unit,
    onToggleSide: () -> Unit,
    onSelectSection: (CustomizerSection) -> Unit,
    onToggleExpanded: () -> Unit,
    onUpdatePattern: (JerseyPattern) -> Unit,
    onUpdateCollar: (CollarType) -> Unit,
    onUpdateSleeveTrim: (SleeveTrimType) -> Unit,
    onUpdateSize: (JerseySize) -> Unit,
    onUpdateCut: (JerseyCut) -> Unit,
    onOpenSizeGuide: () -> Unit,
    onSelectColorTarget: (ColorTarget) -> Unit,
    onApplyPalette: (com.example.data.model.CuratedPalette) -> Unit,
    onApplySwatch: (Long) -> Unit,
    onSelectCrest: (CrestId) -> Unit,
    onUploadCustomLogo: (Uri) -> Unit,
    onUpdateLogoPlacement: (LogoPlacement) -> Unit,
    onUpdateLogoScale: (Float) -> Unit,
    onUpdateSponsorStyle: (SponsorStyle) -> Unit,
    onUpdateSponsorText: (String) -> Unit,
    onUpdatePlayerName: (String) -> Unit,
    onUpdatePlayerNumber: (String) -> Unit,
    onUpdateDorsalFont: (DorsalFontStyle) -> Unit,
    onUpdateSleevePatch: (SleevePatch) -> Unit,
    onSaveDesign: () -> Unit,
    onSavePngGallery: () -> Unit,
    onSharePng: () -> Unit,
    onOpenAiAdvisor: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalAtelierColors.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { onUploadCustomLogo(it) } }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Category Pill + Quick Subtitle
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CategoryPillSelector(
                selected = design.category,
                onSelect = onSelectCategory
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = design.category.subtitleEs.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${design.cut.labelEs} · ${design.size.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Interactive Jersey Canvas Stage (Always Visible)
        Box(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(if (isCustomizerExpanded) 0.48f else 0.78f)
                .padding(horizontal = 16.dp)
        ) {
            InteractiveJerseyStage(
                design = design,
                viewSide = viewSide,
                onToggleSide = onToggleSide,
                modifier = Modifier.fillMaxSize()
            )

            // Top-left Front/Back pill + Swipe indicator
            Surface(
                onClick = onToggleSide,
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, extended.hairlineBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_side_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FlipCameraAndroid,
                        contentDescription = "Girar vista frontal o trasera",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = viewSide.labelEs.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Top-right Utility Rail: Save, Save PNG, Share, Gemini AI
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                StudioRailIconButton(
                    icon = Icons.Outlined.BookmarkBorder,
                    contentDescription = "Guardar diseño en colección",
                    onClick = onSaveDesign,
                    testTag = "save_design_button"
                )
                StudioRailIconButton(
                    icon = Icons.Outlined.Download,
                    contentDescription = "Guardar PNG en galería",
                    onClick = onSavePngGallery,
                    enabled = !isExporting,
                    testTag = "save_png_button"
                )
                StudioRailIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Compartir diseño PNG",
                    onClick = onSharePng,
                    enabled = !isExporting,
                    testTag = "share_png_button"
                )
                StudioRailIconButton(
                    icon = Icons.Outlined.AutoAwesome,
                    contentDescription = "Consultar asesor Gemini",
                    onClick = onOpenAiAdvisor,
                    testTag = "open_ai_advisor_button"
                )
            }

            if (isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(28.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Desliza sobre la prenda para girar",
                style = MaterialTheme.typography.labelSmall,
                color = extended.mutedText,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
            )
        }

        // Bottom-Sheet Style Tabbed Customizer Panel
        Surface(
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extended.hairlineBorder),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .then(if (isCustomizerExpanded) Modifier.weight(0.52f) else Modifier)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Sheet Handle & 4-Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CustomizerSection.entries.forEach { section ->
                            val selected = section == activeSection
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else Color.Transparent
                                    )
                                    .clickable { onSelectSection(section) }
                                    .padding(horizontal = 14.dp)
                                    .testTag("customizer_tab_${section.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = section.labelEs,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else extended.mutedText
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isCustomizerExpanded) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp,
                            contentDescription = if (isCustomizerExpanded) "Contraer panel" else "Expandir panel",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(color = extended.hairlineBorder)

                AnimatedVisibility(
                    visible = isCustomizerExpanded,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (activeSection) {
                            CustomizerSection.CUT -> CutAndSizingTab(
                                design = design,
                                onUpdatePattern = onUpdatePattern,
                                onUpdateCollar = onUpdateCollar,
                                onUpdateSleeveTrim = onUpdateSleeveTrim,
                                onUpdateSize = onUpdateSize,
                                onUpdateCut = onUpdateCut,
                                onOpenSizeGuide = onOpenSizeGuide
                            )
                            CustomizerSection.COLORS -> ColorsTab(
                                design = design,
                                selectedTarget = selectedColorTarget,
                                onSelectTarget = onSelectColorTarget,
                                onApplyPalette = onApplyPalette,
                                onApplySwatch = onApplySwatch
                            )
                            CustomizerSection.CRESTS -> CrestsAndLogosTab(
                                design = design,
                                onSelectCrest = onSelectCrest,
                                onLaunchPhotoPicker = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onUpdateLogoPlacement = onUpdateLogoPlacement,
                                onUpdateLogoScale = onUpdateLogoScale,
                                onUpdateSponsorStyle = onUpdateSponsorStyle,
                                onUpdateSponsorText = onUpdateSponsorText
                            )
                            CustomizerSection.DORSAL -> DorsalTab(
                                design = design,
                                onUpdatePlayerName = onUpdatePlayerName,
                                onUpdatePlayerNumber = onUpdatePlayerNumber,
                                onUpdateDorsalFont = onUpdateDorsalFont,
                                onUpdateSleevePatch = onUpdateSleevePatch
                            )
                        }
                    }
                }

                // Bottom Purchase Bar
                HorizontalDivider(color = extended.hairlineBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(0.36f)) {
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.mutedText
                        )
                        Text(
                            text = "$${design.unitPriceUsd} USD",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    AtelierPrimaryButton(
                        text = "AÑADIR A BOLSA · ${design.size.label}",
                        onClick = onAddToCart,
                        modifier = Modifier
                            .weight(0.64f)
                            .testTag("add_to_cart_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioRailIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    val extended = LocalAtelierColors.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, trailing: @Composable (() -> Unit)? = null) {
    val extended = LocalAtelierColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = extended.mutedText
        )
        trailing?.invoke()
    }
}

@Composable
private fun CutAndSizingTab(
    design: JerseyDesign,
    onUpdatePattern: (JerseyPattern) -> Unit,
    onUpdateCollar: (CollarType) -> Unit,
    onUpdateSleeveTrim: (SleeveTrimType) -> Unit,
    onUpdateSize: (JerseySize) -> Unit,
    onUpdateCut: (JerseyCut) -> Unit,
    onOpenSizeGuide: () -> Unit
) {
    val extended = LocalAtelierColors.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Patrón Minimalista")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(JerseyPattern.entries) { pattern ->
                EditorialChip(
                    label = pattern.labelEs,
                    selected = design.pattern == pattern,
                    onClick = { onUpdatePattern(pattern) }
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Tipo de Cuello")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CollarType.entries) { collar ->
                EditorialChip(
                    label = collar.labelEs,
                    selected = design.collar == collar,
                    onClick = { onUpdateCollar(collar) }
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Remate de Mangas")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SleeveTrimType.entries) { trim ->
                EditorialChip(
                    label = trim.labelEs,
                    selected = design.sleeveTrim == trim,
                    onClick = { onUpdateSleeveTrim(trim) }
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = "Talla & Corte",
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenSizeGuide() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("size_guide_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Straighten,
                        contentDescription = "Abrir guía de tallas",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Guía de tallas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JerseySize.entries.forEach { size ->
                val selected = design.size == size
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else extended.hairlineBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onUpdateSize(size) }
                        .testTag("size_${size.label}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = size.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JerseyCut.entries.forEach { cut ->
                EditorialChip(
                    label = if (cut.extraPriceUsd > 0) "${cut.labelEs} (+$${cut.extraPriceUsd})" else cut.labelEs,
                    selected = design.cut == cut,
                    onClick = { onUpdateCut(cut) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ColorsTab(
    design: JerseyDesign,
    selectedTarget: ColorTarget,
    onSelectTarget: (ColorTarget) -> Unit,
    onApplyPalette: (com.example.data.model.CuratedPalette) -> Unit,
    onApplySwatch: (Long) -> Unit
) {
    val extended = LocalAtelierColors.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Paletas Curadas Quiet Luxury")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(AtelierCatalog.curatedPalettes, key = { it.id }) { palette ->
                Surface(
                    onClick = { onApplyPalette(palette) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extended.hairlineBorder),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(palette.baseHex.toComposeColor())
                                    .border(1.dp, extended.hairlineBorder, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(palette.detailHex.toComposeColor())
                                    .border(1.dp, extended.hairlineBorder, CircleShape)
                            )
                        }
                        Text(
                            text = palette.nameEs,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Zona Independiente")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ColorTarget.entries.forEach { target ->
                val currentHex = when (target) {
                    ColorTarget.BASE -> design.baseColorHex
                    ColorTarget.DETAILS -> design.detailColorHex
                    ColorTarget.COLLAR -> design.collarColorHex
                    ColorTarget.CUFFS -> design.cuffColorHex
                }
                val isSelected = selectedTarget == target
                Surface(
                    onClick = { onSelectTarget(target) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extended.hairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(currentHex.toComposeColor())
                                .border(1.dp, extended.hairlineBorder, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = target.labelEs,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Tonos Arquitectónicos (${selectedTarget.labelEs})")
        val activeHex = when (selectedTarget) {
            ColorTarget.BASE -> design.baseColorHex
            ColorTarget.DETAILS -> design.detailColorHex
            ColorTarget.COLLAR -> design.collarColorHex
            ColorTarget.CUFFS -> design.cuffColorHex
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(AtelierCatalog.individualSwatches, key = { it.nameEs }) { swatch ->
                val selected = activeHex == swatch.hex
                val swatchColor = swatch.hex.toComposeColor()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onApplySwatch(swatch.hex) }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else extended.hairlineBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = swatch.nameEs,
                                tint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = swatch.nameEs,
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun CrestsAndLogosTab(
    design: JerseyDesign,
    onSelectCrest: (CrestId) -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    onUpdateLogoPlacement: (LogoPlacement) -> Unit,
    onUpdateLogoScale: (Float) -> Unit,
    onUpdateSponsorStyle: (SponsorStyle) -> Unit,
    onUpdateSponsorText: (String) -> Unit
) {
    val extended = LocalAtelierColors.current
    val relevantCrests = CrestId.entries.filter {
        it == CrestId.NONE || it == CrestId.CUSTOM || it.category == design.category
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Escudos & Escuderías")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(relevantCrests) { crest ->
                EditorialChip(
                    label = crest.labelEs,
                    selected = design.crestId == crest,
                    onClick = {
                        if (crest == CrestId.CUSTOM && design.customLogoUri == null) {
                            onLaunchPhotoPicker()
                        } else {
                            onSelectCrest(crest)
                        }
                    }
                )
            }
        }
    }

    Surface(
        onClick = onLaunchPhotoPicker,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("upload_custom_logo_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.UploadFile,
                contentDescription = "Subir logo propio",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (design.customLogoUri != null) "Cambiar Logo Propio (Galería)" else "Subir Logo Propio desde Galería",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    if (design.crestId != CrestId.NONE) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader("Posición & Escala")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LogoPlacement.entries) { placement ->
                    EditorialChip(
                        label = placement.labelEs,
                        selected = design.logoPlacement == placement,
                        onClick = { onUpdateLogoPlacement(placement) }
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Tamaño",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText
                )
                Slider(
                    value = design.logoScale,
                    onValueChange = onUpdateLogoScale,
                    valueRange = 0.65f..1.4f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = extended.hairlineBorder
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(design.logoScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Patrocinador Frontal")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SponsorStyle.entries.forEach { style ->
                EditorialChip(
                    label = style.labelEs,
                    selected = design.sponsorStyle == style,
                    onClick = { onUpdateSponsorStyle(style) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (design.sponsorStyle != SponsorStyle.NONE) {
            OutlinedTextField(
                value = design.sponsorText,
                onValueChange = onUpdateSponsorText,
                label = { Text("Texto de patrocinador (máx. 16)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extended.hairlineBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sponsor_text_input")
            )
        }
    }
}

@Composable
private fun DorsalTab(
    design: JerseyDesign,
    onUpdatePlayerName: (String) -> Unit,
    onUpdatePlayerNumber: (String) -> Unit,
    onUpdateDorsalFont: (DorsalFontStyle) -> Unit,
    onUpdateSleevePatch: (SleevePatch) -> Unit
) {
    val extended = LocalAtelierColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = design.playerName,
            onValueChange = onUpdatePlayerName,
            label = {
                Text(
                    if (design.category == SportCategory.F1) "Piloto (máx. 14)" else "Jugador (máx. 14)"
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extended.hairlineBorder
            ),
            modifier = Modifier
                .weight(0.68f)
                .testTag("player_name_input")
        )

        OutlinedTextField(
            value = design.playerNumber,
            onValueChange = onUpdatePlayerNumber,
            label = { Text("Dorsal") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extended.hairlineBorder
            ),
            modifier = Modifier
                .weight(0.32f)
                .testTag("player_number_input")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Tipografía de Dorsal")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DorsalFontStyle.entries.forEach { font ->
                EditorialChip(
                    label = font.labelEs,
                    selected = design.dorsalFont == font,
                    onClick = { onUpdateDorsalFont(font) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Parche en Manga")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SleevePatch.entries) { patch ->
                EditorialChip(
                    label = if (patch.extraPriceUsd > 0) "${patch.labelEs} (+$${patch.extraPriceUsd})" else patch.labelEs,
                    selected = design.sleevePatch == patch,
                    onClick = { onUpdateSleevePatch(patch) }
                )
            }
        }
    }
}
