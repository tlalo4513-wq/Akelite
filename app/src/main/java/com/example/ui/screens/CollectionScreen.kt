package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyViewSide
import com.example.data.model.toComposeColor
import com.example.ui.components.JerseyVectorCanvas
import com.example.ui.theme.LocalAtelierColors

@Composable
fun CollectionScreen(
    designs: List<JerseyDesign>,
    onLoadDesign: (JerseyDesign) -> Unit,
    onDeleteDesign: (String) -> Unit,
    onBackToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToStudio)

    val extended = LocalAtelierColors.current
    val presets = designs.filter { it.isPreset }
    val customSaved = designs.filter { !it.isPreset }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "COLECCIÓN BASE",
                        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Cuatro siluetas editoriales de Fútbol y Fórmula 1 listas para personalizar, junto a tus creaciones guardadas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.mutedText
                    )
                }
            }

            if (customSaved.isNotEmpty()) {
                item {
                    Text(
                        text = "TUS DISEÑOS GUARDADOS (${customSaved.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.mutedText,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(customSaved, key = { it.id }) { design ->
                    CollectionDesignCard(
                        design = design,
                        onLoad = { onLoadDesign(design) },
                        onDelete = { onDeleteDesign(design.id) }
                    )
                }
            }

            item {
                Text(
                    text = "EDICIONES CURADAS ATELIER (${presets.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.mutedText,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(presets, key = { it.id }) { design ->
                CollectionDesignCard(
                    design = design,
                    onLoad = { onLoadDesign(design) },
                    onDelete = null
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CollectionDesignCard(
    design: JerseyDesign,
    onLoad: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val extended = LocalAtelierColors.current
    Surface(
        onClick = onLoad,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("collection_card_${design.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 92.dp, height = 108.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, extended.hairlineBorder, RoundedCornerShape(12.dp))
                    .padding(6.dp)
            ) {
                JerseyVectorCanvas(
                    design = design,
                    side = JerseyViewSide.FRONT,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = design.category.labelEs.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.mutedText
                    )
                    Text(
                        text = "$${design.unitPriceUsd} USD",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = design.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${design.pattern.labelEs} · ${design.collar.labelEs} · #${design.playerNumber.ifBlank { "--" }} ${design.playerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(design.baseColorHex.toComposeColor())
                                .border(1.dp, extended.hairlineBorder, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(design.detailColorHex.toComposeColor())
                                .border(1.dp, extended.hairlineBorder, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(design.collarColorHex.toComposeColor())
                                .border(1.dp, extended.hairlineBorder, CircleShape)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onDelete != null) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Eliminar diseño guardado",
                                    tint = extended.mutedText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, extended.hairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Editar",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
