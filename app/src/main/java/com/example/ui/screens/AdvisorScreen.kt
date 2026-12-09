package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ai.AiJerseyConcept
import com.example.ai.GroundingSource
import com.example.data.model.JerseyDesign
import com.example.data.model.toComposeColor
import com.example.ui.AiAdvisorMode
import com.example.ui.AiConceptUiState
import com.example.ui.AiTextUiState
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.EditorialChip
import com.example.ui.theme.LocalAtelierColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvisorScreen(
    currentDesign: JerseyDesign,
    aiMode: AiAdvisorMode,
    aiTextState: AiTextUiState,
    aiConceptState: AiConceptUiState,
    onSelectMode: (AiAdvisorMode) -> Unit,
    onRunGroundedSearch: (String) -> Unit,
    onRunDeepCritique: (String) -> Unit,
    onGenerateConcept: (String, Uri?) -> Unit,
    onApplyConcept: (AiJerseyConcept) -> Unit,
    onBackToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToStudio)

    val extended = LocalAtelierColors.current
    val context = LocalContext.current
    var searchInput by rememberSaveable { mutableStateOf("") }
    var critiqueFocus by rememberSaveable { mutableStateOf("") }
    var conceptPrompt by rememberSaveable { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> selectedImageUri = uri }
    )

    val trendSuggestions = remember {
        listOf(
            "Colores y dorsales actuales de escuderías F1",
            "Tendencias minimalistas en equipaciones europeas",
            "Historia del Verde Británico en automovilismo",
            "Dorsales icónicos de mediocampistas elegantes"
        )
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ASESOR ATELIER AI",
                        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tendencias en tiempo real con Google Search, crítica profunda de sastrería y generación de paletas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.mutedText
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AiAdvisorMode.entries) { mode ->
                        EditorialChip(
                            label = mode.labelEs,
                            selected = aiMode == mode,
                            onClick = { onSelectMode(mode) }
                        )
                    }
                }
            }

            when (aiMode) {
                AiAdvisorMode.TRENDS_SEARCH -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.TravelExplore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "BÚSQUEDA EDITORIAL EN VIVO",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    trendSuggestions.forEach { suggestion ->
                                        Surface(
                                            onClick = {
                                                searchInput = suggestion
                                                onRunGroundedSearch(suggestion)
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, extended.hairlineBorder)
                                        ) {
                                            Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = searchInput,
                                    onValueChange = { searchInput = it },
                                    label = { Text("Consulta sobre clubes, pilotos, dorsales o tendencias...") },
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = extended.hairlineBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_search_input")
                                )

                                AtelierPrimaryButton(
                                    text = "CONSULTAR CON GOOGLE SEARCH",
                                    onClick = { onRunGroundedSearch(searchInput) },
                                    enabled = searchInput.isNotBlank() && aiTextState !is AiTextUiState.Loading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_search_submit")
                                )
                            }
                        }
                    }

                    item {
                        AiTextResponseCard(
                            state = aiTextState,
                            onOpenSource = { uri ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
                                }
                            }
                        )
                    }
                }

                AiAdvisorMode.DEEP_CRITIQUE -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "DIRECTOR CREATIVO · RAZONAMIENTO PROFUNDO",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = "Analizando diseño actual: ${currentDesign.title} (${currentDesign.category.labelEs}, ${currentDesign.pattern.labelEs}, ${currentDesign.collar.labelEs})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.mutedText
                                )

                                OutlinedTextField(
                                    value = critiqueFocus,
                                    onValueChange = { critiqueFocus = it },
                                    label = { Text("Enfoque opcional (ej. contraste dorsal, tejido de verano)") },
                                    maxLines = 2,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = extended.hairlineBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                AtelierPrimaryButton(
                                    text = "EVALUAR PRENDA ACTUAL",
                                    onClick = { onRunDeepCritique(critiqueFocus) },
                                    enabled = aiTextState !is AiTextUiState.Loading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_critique_submit")
                                )
                            }
                        }
                    }

                    item {
                        AiTextResponseCard(
                            state = aiTextState,
                            onOpenSource = {}
                        )
                    }
                }

                AiAdvisorMode.CONCEPT_STUDIO -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "GENERADOR DE CONCEPTO BESPOKE",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedTextField(
                                    value = conceptPrompt,
                                    onValueChange = { conceptPrompt = it },
                                    label = { Text("Describe tu inspiración (ej. Mónaco nocturno, Milán 1964)") },
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = extended.hairlineBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_concept_input")
                                )

                                Surface(
                                    onClick = {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, extended.hairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (selectedImageUri != null) {
                                            AsyncImage(
                                                model = selectedImageUri,
                                                contentDescription = "Imagen de referencia",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Outlined.Image,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = if (selectedImageUri != null) "Referencia visual cargada (toca para cambiar)" else "Opcional: adjuntar foto de inspiración cromática",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                AtelierPrimaryButton(
                                    text = "DISEÑAR CONCEPTO APLICABLE",
                                    onClick = { onGenerateConcept(conceptPrompt, selectedImageUri) },
                                    enabled = aiConceptState !is AiConceptUiState.Loading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_concept_submit")
                                )
                            }
                        }
                    }

                    item {
                        when (aiConceptState) {
                            AiConceptUiState.Idle -> Unit
                            AiConceptUiState.Loading -> {
                                LoadingEditorialCard("Componiendo propuesta cromática y patrón...")
                            }
                            is AiConceptUiState.Error -> {
                                ErrorEditorialCard(aiConceptState.message)
                            }
                            is AiConceptUiState.Success -> {
                                val c = aiConceptState.concept
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, extended.hairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = c.category.labelEs.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extended.mutedText
                                        )
                                        Text(
                                            text = c.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = c.editorialNote,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(c.baseColorHex, c.detailColorHex, c.collarColorHex, c.cuffColorHex).forEach { hex ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(hex.toComposeColor())
                                                        .border(1.dp, extended.hairlineBorder, CircleShape)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${c.pattern.labelEs} · ${c.collar.labelEs} · #${c.playerNumber} ${c.playerName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extended.mutedText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        AtelierPrimaryButton(
                                            text = "APLICAR AL ESTUDIO",
                                            onClick = { onApplyConcept(c) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("apply_ai_concept_button")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AiTextResponseCard(
    state: AiTextUiState,
    onOpenSource: (String) -> Unit
) {
    val extended = LocalAtelierColors.current
    when (state) {
        AiTextUiState.Idle -> Unit
        AiTextUiState.Loading -> LoadingEditorialCard("Consultando inteligencia editorial...")
        is AiTextUiState.Error -> ErrorEditorialCard(state.message)
        is AiTextUiState.Streaming -> {
            StreamingOrFinalTextCard(
                text = state.text,
                sources = state.sources,
                isStreaming = true,
                onOpenSource = onOpenSource
            )
        }
        is AiTextUiState.Success -> {
            StreamingOrFinalTextCard(
                text = state.text,
                sources = state.sources,
                isStreaming = false,
                onOpenSource = onOpenSource
            )
        }
    }
}

@Composable
private fun StreamingOrFinalTextCard(
    text: String,
    sources: List<GroundingSource>,
    isStreaming: Boolean,
    onOpenSource: (String) -> Unit
) {
    val extended = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isStreaming) "REDACTANDO..." else "INFORME ATELIER",
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.mutedText
                )
                if (isStreaming) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (sources.isNotEmpty()) {
                HorizontalDivider(color = extended.hairlineBorder)
                Text(
                    text = "FUENTES VERIFICADAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.mutedText
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sources.take(5).forEach { source ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenSource(source.uri) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = source.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = "Abrir fuente web",
                                tint = extended.mutedText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingEditorialCard(message: String) {
    val extended = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ErrorEditorialCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
    }
}
