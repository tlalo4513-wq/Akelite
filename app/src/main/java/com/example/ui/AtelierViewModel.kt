package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiJerseyConcept
import com.example.ai.AtelierAiRepository
import com.example.ai.GroundingSource
import com.example.data.local.AtelierDatabase
import com.example.data.model.AtelierCatalog
import com.example.data.model.CartItem
import com.example.data.model.CollarType
import com.example.data.model.ColorTarget
import com.example.data.model.CrestId
import com.example.data.model.CuratedPalette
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
import com.example.data.repository.AtelierRepository
import com.example.util.JerseyPngExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "AtelierViewModel"

enum class AtelierTab(val labelEs: String) {
    STUDIO("Estudio"),
    COLLECTION("Colección"),
    ADVISOR("Asesor AI"),
    CART("Bolsa")
}

enum class CustomizerSection(val labelEs: String) {
    CUT("Corte"),
    COLORS("Colores"),
    CRESTS("Escudos"),
    DORSAL("Dorsal")
}

enum class AiAdvisorMode(val labelEs: String, val badgeEs: String) {
    TRENDS_SEARCH("Tendencias", "Search Grounding"),
    DEEP_CRITIQUE("Sastrería Profunda", "High Thinking"),
    CONCEPT_STUDIO("Generar Concepto", "Diseño & Visión")
}

enum class CheckoutStep {
    BAG,
    SHIPPING,
    REVIEW,
    CONFIRMED
}

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data object Loading : AiTextUiState
    data class Streaming(
        val text: String,
        val sources: List<GroundingSource> = emptyList()
    ) : AiTextUiState

    data class Success(
        val text: String,
        val sources: List<GroundingSource> = emptyList()
    ) : AiTextUiState

    data class Error(val message: String) : AiTextUiState
}

sealed interface AiConceptUiState {
    data object Idle : AiConceptUiState
    data object Loading : AiConceptUiState
    data class Success(val concept: AiJerseyConcept) : AiConceptUiState
    data class Error(val message: String) : AiConceptUiState
}

data class CheckoutFormState(
    val fullName: String = "",
    val email: String = "",
    val cityAndAddress: String = "",
    val atelierNotes: String = "",
    val orderReference: String = ""
)

class AtelierViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AtelierRepository(
        dao = AtelierDatabase.getInstance(application).atelierDao(),
        context = application.applicationContext
    )
    private val aiRepository = AtelierAiRepository()

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val savedDesigns: StateFlow<List<JerseyDesign>> = repository.savedDesigns
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AtelierCatalog.preloadedDesigns
        )

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _activeTab = MutableStateFlow(AtelierTab.STUDIO)
    val activeTab: StateFlow<AtelierTab> = _activeTab.asStateFlow()

    private val _currentDesign = MutableStateFlow(
        AtelierCatalog.preloadedDesigns.first().copy(
            id = UUID.randomUUID().toString(),
            isPreset = false
        )
    )
    val currentDesign: StateFlow<JerseyDesign> = _currentDesign.asStateFlow()

    private val _viewSide = MutableStateFlow(JerseyViewSide.FRONT)
    val viewSide: StateFlow<JerseyViewSide> = _viewSide.asStateFlow()

    private val _activeCustomizerSection = MutableStateFlow(CustomizerSection.CUT)
    val activeCustomizerSection: StateFlow<CustomizerSection> = _activeCustomizerSection.asStateFlow()

    private val _selectedColorTarget = MutableStateFlow(ColorTarget.BASE)
    val selectedColorTarget: StateFlow<ColorTarget> = _selectedColorTarget.asStateFlow()

    private val _showSizeGuide = MutableStateFlow(false)
    val showSizeGuide: StateFlow<Boolean> = _showSizeGuide.asStateFlow()

    private val _isCustomizerExpanded = MutableStateFlow(true)
    val isCustomizerExpanded: StateFlow<Boolean> = _isCustomizerExpanded.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _checkoutStep = MutableStateFlow(CheckoutStep.BAG)
    val checkoutStep: StateFlow<CheckoutStep> = _checkoutStep.asStateFlow()

    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    val checkoutForm: StateFlow<CheckoutFormState> = _checkoutForm.asStateFlow()

    // AI Advisor State
    private val _aiMode = MutableStateFlow(AiAdvisorMode.TRENDS_SEARCH)
    val aiMode: StateFlow<AiAdvisorMode> = _aiMode.asStateFlow()

    private val _aiTextState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val aiTextState: StateFlow<AiTextUiState> = _aiTextState.asStateFlow()

    private val _aiConceptState = MutableStateFlow<AiConceptUiState>(AiConceptUiState.Idle)
    val aiConceptState: StateFlow<AiConceptUiState> = _aiConceptState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensurePresetsSeeded()
        }
    }

    fun selectTab(tab: AtelierTab) {
        _activeTab.value = tab
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun toggleViewSide() {
        _viewSide.update { if (it == JerseyViewSide.FRONT) JerseyViewSide.BACK else JerseyViewSide.FRONT }
    }

    fun setViewSide(side: JerseyViewSide) {
        _viewSide.value = side
    }

    fun selectCustomizerSection(section: CustomizerSection) {
        _activeCustomizerSection.value = section
        _isCustomizerExpanded.value = true
        if (section == CustomizerSection.DORSAL) {
            _viewSide.value = JerseyViewSide.BACK
        } else if (section == CustomizerSection.CRESTS) {
            _viewSide.value = JerseyViewSide.FRONT
        }
    }

    fun toggleCustomizerExpanded() {
        _isCustomizerExpanded.update { !it }
    }

    fun setShowSizeGuide(show: Boolean) {
        _showSizeGuide.value = show
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun switchCategory(category: SportCategory) {
        _currentDesign.update { current ->
            if (current.category == category) return@update current
            val defaultPreset = AtelierCatalog.preloadedDesigns.first { it.category == category }
            current.copy(
                category = category,
                collar = if (category == SportCategory.F1) CollarType.F1_TECHNICAL else CollarType.POLO,
                pattern = if (category == SportCategory.F1) JerseyPattern.F1_AERO_PANELS else JerseyPattern.SUBTLE_STRIPES,
                crestId = if (current.crestId == CrestId.CUSTOM) CrestId.CUSTOM else defaultPreset.crestId,
                dorsalFont = if (category == SportCategory.F1) DorsalFontStyle.F1_TECHNICAL else DorsalFontStyle.CLASSIC,
                sleevePatch = if (category == SportCategory.F1) SleevePatch.F1_APEX_FIN else SleevePatch.NONE
            )
        }
    }

    fun updatePattern(pattern: JerseyPattern) {
        _currentDesign.update { it.copy(pattern = pattern) }
    }

    fun updateCollar(collar: CollarType) {
        _currentDesign.update { it.copy(collar = collar) }
    }

    fun updateSleeveTrim(trim: SleeveTrimType) {
        _currentDesign.update { it.copy(sleeveTrim = trim) }
    }

    fun updateSize(size: JerseySize) {
        _currentDesign.update { it.copy(size = size) }
    }

    fun updateCut(cut: JerseyCut) {
        _currentDesign.update { it.copy(cut = cut) }
    }

    fun selectColorTarget(target: ColorTarget) {
        _selectedColorTarget.value = target
    }

    fun applyCuratedPalette(palette: CuratedPalette) {
        _currentDesign.update {
            it.copy(
                baseColorHex = palette.baseHex,
                detailColorHex = palette.detailHex,
                collarColorHex = palette.collarHex,
                cuffColorHex = palette.cuffHex
            )
        }
    }

    fun applySwatchToTarget(hex: Long) {
        _currentDesign.update { current ->
            when (_selectedColorTarget.value) {
                ColorTarget.BASE -> current.copy(baseColorHex = hex)
                ColorTarget.DETAILS -> current.copy(detailColorHex = hex)
                ColorTarget.COLLAR -> current.copy(collarColorHex = hex)
                ColorTarget.CUFFS -> current.copy(cuffColorHex = hex)
            }
        }
    }

    fun selectCrest(crestId: CrestId) {
        _currentDesign.update { it.copy(crestId = crestId) }
        _viewSide.value = JerseyViewSide.FRONT
    }

    fun setCustomLogoUri(uri: Uri) {
        _currentDesign.update {
            it.copy(
                crestId = CrestId.CUSTOM,
                customLogoUri = uri.toString()
            )
        }
        _viewSide.value = JerseyViewSide.FRONT
    }

    fun updateLogoPlacement(placement: LogoPlacement) {
        _currentDesign.update { it.copy(logoPlacement = placement) }
        _viewSide.value = JerseyViewSide.FRONT
    }

    fun updateLogoScale(scale: Float) {
        _currentDesign.update { it.copy(logoScale = scale.coerceIn(0.65f, 1.4f)) }
    }

    fun updateSponsorStyle(style: SponsorStyle) {
        _currentDesign.update { it.copy(sponsorStyle = style) }
        _viewSide.value = JerseyViewSide.FRONT
    }

    fun updateSponsorText(text: String) {
        _currentDesign.update { it.copy(sponsorText = text.uppercase().take(16)) }
    }

    fun updatePlayerName(name: String) {
        _currentDesign.update { it.copy(playerName = name.uppercase().take(14)) }
        _viewSide.value = JerseyViewSide.BACK
    }

    fun updatePlayerNumber(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(2)
        val clamped = digitsOnly.toIntOrNull()?.coerceIn(0, 99)?.toString() ?: ""
        _currentDesign.update { it.copy(playerNumber = clamped) }
        _viewSide.value = JerseyViewSide.BACK
    }

    fun updateDorsalFont(font: DorsalFontStyle) {
        _currentDesign.update { it.copy(dorsalFont = font) }
        _viewSide.value = JerseyViewSide.BACK
    }

    fun updateSleevePatch(patch: SleevePatch) {
        _currentDesign.update { it.copy(sleevePatch = patch) }
        _viewSide.value = JerseyViewSide.FRONT
    }

    fun updateDesignTitle(title: String) {
        _currentDesign.update { it.copy(title = title.take(28)) }
    }

    fun loadDesignIntoStudio(design: JerseyDesign) {
        _currentDesign.value = design.copy(
            id = if (design.isPreset) UUID.randomUUID().toString() else design.id,
            isPreset = false,
            updatedAt = System.currentTimeMillis()
        )
        _activeTab.value = AtelierTab.STUDIO
        _viewSide.value = JerseyViewSide.FRONT
        _snackbarMessage.value = "\"${design.title}\" cargado en el estudio"
    }

    fun saveCurrentDesign() {
        viewModelScope.launch {
            val toSave = _currentDesign.value.let { d ->
                if (d.title == "Diseño Personalizado" || d.title.isBlank()) {
                    val autoTitle = "${d.category.labelEs} #${d.playerNumber.ifBlank { "00" }}"
                    d.copy(title = autoTitle)
                } else {
                    d
                }
            }
            _currentDesign.value = toSave
            repository.saveCustomDesign(toSave)
            _snackbarMessage.value = "Diseño guardado en tu Colección"
        }
    }

    fun deleteSavedDesign(id: String) {
        viewModelScope.launch {
            repository.deleteCustomDesign(id)
            _snackbarMessage.value = "Diseño eliminado"
        }
    }

    fun addCurrentDesignToCart() {
        viewModelScope.launch {
            repository.addToCart(_currentDesign.value)
            _checkoutStep.value = CheckoutStep.BAG
            _snackbarMessage.value = "Añadido a la bolsa (${_currentDesign.value.size.label})"
        }
    }

    fun updateCartItemQuantity(id: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(id, quantity)
        }
    }

    fun removeCartItem(id: String) {
        viewModelScope.launch {
            repository.removeCartItem(id)
        }
    }

    fun exportAndShareJersey(saveOnlyToGallery: Boolean) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val context = getApplication<Application>()
                val design = _currentDesign.value
                val bitmap = JerseyPngExporter.renderEditorialSpecBitmap(design)
                if (saveOnlyToGallery) {
                    val result = JerseyPngExporter.saveBitmapToGallery(context, bitmap, design.title)
                    result.onSuccess {
                        _snackbarMessage.value = "Imagen PNG frente/espalda guardada en Galería"
                    }.onFailure { err ->
                        _snackbarMessage.value = err.localizedMessage ?: "No se pudo guardar el PNG"
                    }
                } else {
                    val uri = JerseyPngExporter.createShareablePngUri(context, bitmap)
                    JerseyPngExporter.launchShareSheet(context, uri, design.title)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error exporting jersey PNG", e)
                _snackbarMessage.value = "Error al exportar imagen: ${e.localizedMessage}"
            } finally {
                _isExporting.value = false
            }
        }
    }

    // Checkout Flow (2-step simulated purchase)
    fun setCheckoutStep(step: CheckoutStep) {
        _checkoutStep.value = step
    }

    fun updateCheckoutForm(transform: (CheckoutFormState) -> CheckoutFormState) {
        _checkoutForm.update(transform)
    }

    fun confirmSimulatedOrder() {
        viewModelScope.launch {
            val ref = "AK-${(100000..999999).random()}"
            _checkoutForm.update { it.copy(orderReference = ref) }
            repository.clearCart()
            _checkoutStep.value = CheckoutStep.CONFIRMED
        }
    }

    fun resetCheckoutToBag() {
        _checkoutStep.value = CheckoutStep.BAG
        _activeTab.value = AtelierTab.STUDIO
    }

    // Gemini AI Advisor
    fun selectAiMode(mode: AiAdvisorMode) {
        _aiMode.value = mode
    }

    fun runGroundedTrendSearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _aiTextState.value = AiTextUiState.Loading
            try {
                aiRepository.streamGroundedTrends(query).collect { update ->
                    _aiTextState.value = if (update.isComplete) {
                        AiTextUiState.Success(update.text, update.sources)
                    } else {
                        AiTextUiState.Streaming(update.text, update.sources)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Grounded search timed out", e)
                _aiTextState.value = AiTextUiState.Error(
                    "La consulta tardó demasiado. Intenta con una pregunta más concreta."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Grounded search failed", e)
                _aiTextState.value = AiTextUiState.Error(
                    e.localizedMessage ?: "Error al consultar tendencias con Gemini."
                )
            }
        }
    }

    fun runDeepDesignCritique(focusPrompt: String) {
        viewModelScope.launch {
            _aiTextState.value = AiTextUiState.Loading
            try {
                aiRepository.streamDeepDesignCritique(_currentDesign.value, focusPrompt).collect { update ->
                    _aiTextState.value = if (update.isComplete) {
                        AiTextUiState.Success(update.text)
                    } else {
                        AiTextUiState.Streaming(update.text)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Deep design critique timed out", e)
                _aiTextState.value = AiTextUiState.Error(
                    "El análisis profundo excedió el tiempo límite. Inténtalo de nuevo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Deep design critique failed", e)
                _aiTextState.value = AiTextUiState.Error(
                    e.localizedMessage ?: "No se pudo completar el análisis del director creativo."
                )
            }
        }
    }

    fun generateAiConcept(promptText: String, imageUri: Uri?) {
        viewModelScope.launch {
            _aiConceptState.value = AiConceptUiState.Loading
            try {
                val bitmap = imageUri?.let { loadScaledBitmap(it) }
                val concept = aiRepository.generateJerseyConcept(
                    promptText = promptText.ifBlank { "Edición minimalista de lujo silencioso" },
                    referenceBitmap = bitmap,
                    preferredCategory = _currentDesign.value.category
                )
                _aiConceptState.value = AiConceptUiState.Success(concept)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Concept generation timed out", e)
                _aiConceptState.value = AiConceptUiState.Error(
                    "La generación del concepto tardó demasiado. Vuelve a intentarlo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Concept generation failed", e)
                _aiConceptState.value = AiConceptUiState.Error(
                    e.localizedMessage ?: "Error al generar el concepto de diseño."
                )
            }
        }
    }

    fun applyConceptToStudio(concept: AiJerseyConcept) {
        _currentDesign.update { current ->
            current.copy(
                id = UUID.randomUUID().toString(),
                title = concept.title,
                category = concept.category,
                pattern = concept.pattern,
                collar = concept.collar,
                sleeveTrim = concept.sleeveTrim,
                baseColorHex = concept.baseColorHex,
                detailColorHex = concept.detailColorHex,
                collarColorHex = concept.collarColorHex,
                cuffColorHex = concept.cuffColorHex,
                sponsorText = concept.sponsorText,
                sponsorStyle = if (concept.category == SportCategory.F1) SponsorStyle.TELEMETRY else SponsorStyle.WORDMARK,
                playerName = concept.playerName,
                playerNumber = concept.playerNumber,
                dorsalFont = if (concept.category == SportCategory.F1) DorsalFontStyle.F1_TECHNICAL else DorsalFontStyle.CLASSIC,
                crestId = if (concept.category == SportCategory.F1) CrestId.APEX_MOTORSPORT else CrestId.ATELIER_FC,
                isPreset = false,
                updatedAt = System.currentTimeMillis()
            )
        }
        _activeTab.value = AtelierTab.STUDIO
        _viewSide.value = JerseyViewSide.FRONT
        _snackbarMessage.value = "Concepto \"${concept.title}\" aplicado"
    }

    private suspend fun loadScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val maxDim = maxOf(info.size.width, info.size.height)
                    if (maxDim > 1024) {
                        val ratio = 1024f / maxDim
                        decoder.setTargetSize(
                            (info.size.width * ratio).toInt().coerceAtLeast(1),
                            (info.size.height * ratio).toInt().coerceAtLeast(1)
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(resolver, uri)
            }
            val maxDim = maxOf(raw.width, raw.height)
            if (maxDim > 1024) {
                val scale = 1024f / maxDim
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }
        }.getOrNull()
    }
}
