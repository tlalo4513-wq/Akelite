package com.example.data.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class SportCategory(val labelEs: String, val subtitleEs: String) {
    FOOTBALL("Fútbol", "Sastrería de Club & Selección"),
    F1("Fórmula 1", "Ingeniería Paddock Teamwear")
}

enum class JerseyViewSide(val labelEs: String) {
    FRONT("Frente"),
    BACK("Espalda")
}

enum class JerseyPattern(val labelEs: String, val f1Only: Boolean = false) {
    SOLID("Liso"),
    SUBTLE_STRIPES("Franjas"),
    SOFT_GRADIENT("Degradado"),
    HALF_AND_HALF("Mitad / Mitad"),
    CHEVRON("Chevron"),
    F1_AERO_PANELS("Aero F1", f1Only = false)
}

enum class CollarType(val labelEs: String) {
    CREW("Redondo"),
    V_NECK("Cuello V"),
    POLO("Cuello Polo"),
    F1_TECHNICAL("Técnico F1")
}

enum class SleeveTrimType(val labelEs: String) {
    MINIMAL("Limpio"),
    CONTRAST_CUFF("Puño Contraste"),
    PIPING("Ribete Fino")
}

enum class CrestId(val labelEs: String, val category: SportCategory?) {
    NONE("Sin Escudo", null),
    ATELIER_FC("Atelier FC", SportCategory.FOOTBALL),
    CROWN_ATHLETIC("Crown XI", SportCategory.FOOTBALL),
    NORDIC_CLUB("Nordic Club", SportCategory.FOOTBALL),
    OLYMPIA_HERITAGE("Olympia", SportCategory.FOOTBALL),
    SCUDERIA_ROSSO("Scuderia Rosso", SportCategory.F1),
    APEX_MOTORSPORT("Apex GP", SportCategory.F1),
    BRITISH_RACING("BRG Works", SportCategory.F1),
    CARBON_DYNAMICS("Carbon Lab", SportCategory.F1),
    CUSTOM("Logo Propio", null)
}

enum class LogoPlacement(val labelEs: String) {
    LEFT_CHEST("Pecho Izq."),
    CENTER_CHEST("Centro"),
    LEFT_SLEEVE("Manga Izq."),
    RIGHT_SLEEVE("Manga Der.")
}

enum class SponsorStyle(val labelEs: String) {
    NONE("Sin Patrocinador"),
    WORDMARK("Minimalista"),
    TELEMETRY("Técnico F1")
}

enum class DorsalFontStyle(val labelEs: String) {
    CLASSIC("Clásica"),
    F1_TECHNICAL("Técnica F1"),
    MODERN_GEOMETRIC("Geométrica")
}

enum class SleevePatch(val labelEs: String, val extraPriceUsd: Int) {
    NONE("Sin Parche", 0),
    HERITAGE_STAR("Sello Continental", 12),
    F1_APEX_FIN("Emblema Paddock", 14)
}

enum class JerseySize(val label: String, val chestCm: String, val lengthCm: String) {
    XS("XS", "88 - 92", "69"),
    S("S", "93 - 97", "71"),
    M("M", "98 - 103", "73"),
    L("L", "104 - 109", "75"),
    XL("XL", "110 - 116", "77"),
    XXL("XXL", "117 - 123", "79")
}

enum class JerseyCut(val labelEs: String, val descriptionEs: String, val extraPriceUsd: Int) {
    SLIM_PLAYER("Slim / Jugador", "Ajuste anatómico de competición, tejido micro-perforado 145g/m².", 25),
    REGULAR_FAN("Regular / Aficionado", "Caída estructurada de uso diario, piqué técnico 180g/m².", 0)
}

enum class ColorTarget(val labelEs: String) {
    BASE("Base"),
    DETAILS("Detalles"),
    COLLAR("Cuello"),
    CUFFS("Puños")
}

data class CuratedPalette(
    val id: String,
    val nameEs: String,
    val baseHex: Long,
    val detailHex: Long,
    val collarHex: Long,
    val cuffHex: Long
)

data class SwatchOption(
    val nameEs: String,
    val hex: Long
)

data class JerseyDesign(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Diseño Personalizado",
    val category: SportCategory = SportCategory.FOOTBALL,
    val pattern: JerseyPattern = JerseyPattern.SOLID,
    val collar: CollarType = CollarType.CREW,
    val sleeveTrim: SleeveTrimType = SleeveTrimType.PIPING,
    val baseColorHex: Long = 0xFFF3F1EC,
    val detailColorHex: Long = 0xFF141414,
    val collarColorHex: Long = 0xFF141414,
    val cuffColorHex: Long = 0xFF141414,
    val crestId: CrestId = CrestId.ATELIER_FC,
    val customLogoUri: String? = null,
    val logoPlacement: LogoPlacement = LogoPlacement.LEFT_CHEST,
    val logoScale: Float = 1.0f,
    val sponsorText: String = "ATELIER",
    val sponsorStyle: SponsorStyle = SponsorStyle.WORDMARK,
    val playerName: String = "ATELIER",
    val playerNumber: String = "10",
    val dorsalFont: DorsalFontStyle = DorsalFontStyle.CLASSIC,
    val sleevePatch: SleevePatch = SleevePatch.NONE,
    val size: JerseySize = JerseySize.M,
    val cut: JerseyCut = JerseyCut.REGULAR_FAN,
    val isPreset: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val unitPriceUsd: Int
        get() {
            val basePrice = if (category == SportCategory.F1) 145 else 125
            val cutExtra = cut.extraPriceUsd
            val dorsalExtra = if (playerName.isNotBlank() || playerNumber.isNotBlank()) 18 else 0
            val customLogoExtra = if (crestId == CrestId.CUSTOM && !customLogoUri.isNullOrBlank()) 15 else 0
            val patchExtra = sleevePatch.extraPriceUsd
            return basePrice + cutExtra + dorsalExtra + customLogoExtra + patchExtra
        }

    fun technicalSummary(): String {
        val fabric = if (category == SportCategory.F1) {
            "Tejido técnico de ingeniería carbono-piqué con paneles de ventilación láser"
        } else {
            "Jacquard italiano transpirable con costuras planas selladas por ultrasonido"
        }
        val crestLabel = if (crestId == CrestId.CUSTOM) "Escudo propio termosellado" else crestId.labelEs
        val dorsalLabel = if (playerName.isNotBlank() || playerNumber.isNotBlank()) {
            "Dorsal ${playerNumber.ifBlank { "--" }} ${playerName.ifBlank { "" }} (${dorsalFont.labelEs})".trim()
        } else {
            "Sin dorsal"
        }
        return "$fabric · ${cut.labelEs} · Talla ${size.label} · $crestLabel · $dorsalLabel"
    }
}

data class CartItem(
    val id: String = UUID.randomUUID().toString(),
    val design: JerseyDesign,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
) {
    val lineTotalUsd: Int get() = design.unitPriceUsd * quantity
}

object AtelierCatalog {
    val curatedPalettes = listOf(
        CuratedPalette("bone_obsidian", "Blanco Hueso / Negro", 0xFFF3F1EC, 0xFF141414, 0xFF141414, 0xFF141414),
        CuratedPalette("scuderia_ivory", "Rojo Escudería / Marfil", 0xFF9E1B1E, 0xFFF7F6F2, 0xFF141414, 0xFFF7F6F2),
        CuratedPalette("brg_cream", "Verde Británico / Crema", 0xFF133829, 0xFFE8E1D1, 0xFFE8E1D1, 0xFF0A1D15),
        CuratedPalette("navy_silver", "Azul Marino / Plata", 0xFF132238, 0xFFB8BCC4, 0xFF0C1524, 0xFFB8BCC4),
        CuratedPalette("papaya_carbon", "Papaya / Carbón", 0xFFD9642B, 0xFF18181B, 0xFF18181B, 0xFF18181B),
        CuratedPalette("noir_titanium", "Negro Mate / Titanio", 0xFF141414, 0xFF8E8E93, 0xFF262626, 0xFF8E8E93)
    )

    val individualSwatches = listOf(
        SwatchOption("Hueso", 0xFFF3F1EC),
        SwatchOption("Marfil", 0xFFFAFAFA),
        SwatchOption("Crema", 0xFFE8E1D1),
        SwatchOption("Champán", 0xFFCBBBA0),
        SwatchOption("Plata", 0xFFB8BCC4),
        SwatchOption("Titanio", 0xFF8E8E93),
        SwatchOption("Grafito", 0xFF2E2E32),
        SwatchOption("Carbón", 0xFF141414),
        SwatchOption("Marino", 0xFF132238),
        SwatchOption("Verde BRG", 0xFF133829),
        SwatchOption("Burdeos", 0xFF5A161E),
        SwatchOption("Rojo Scuderia", 0xFF9E1B1E),
        SwatchOption("Papaya", 0xFFD9642B),
        SwatchOption("Azul Glaciar", 0xFF3E5C76)
    )

    val preloadedDesigns = listOf(
        JerseyDesign(
            id = "preset_milano_editorial",
            title = "Milano Editorial",
            category = SportCategory.FOOTBALL,
            pattern = JerseyPattern.SUBTLE_STRIPES,
            collar = CollarType.POLO,
            sleeveTrim = SleeveTrimType.CONTRAST_CUFF,
            baseColorHex = 0xFFF3F1EC,
            detailColorHex = 0xFF1A1A1A,
            collarColorHex = 0xFF141414,
            cuffColorHex = 0xFF141414,
            crestId = CrestId.ATELIER_FC,
            sponsorText = "MILANO",
            sponsorStyle = SponsorStyle.WORDMARK,
            playerName = "BELLINI",
            playerNumber = "10",
            dorsalFont = DorsalFontStyle.CLASSIC,
            sleevePatch = SleevePatch.HERITAGE_STAR,
            size = JerseySize.M,
            cut = JerseyCut.REGULAR_FAN,
            isPreset = true
        ),
        JerseyDesign(
            id = "preset_nocturne_club",
            title = "Nocturne XI",
            category = SportCategory.FOOTBALL,
            pattern = JerseyPattern.CHEVRON,
            collar = CollarType.V_NECK,
            sleeveTrim = SleeveTrimType.PIPING,
            baseColorHex = 0xFF141414,
            detailColorHex = 0xFFCBBBA0,
            collarColorHex = 0xFFCBBBA0,
            cuffColorHex = 0xFFCBBBA0,
            crestId = CrestId.CROWN_ATHLETIC,
            sponsorText = "NOCTURNE",
            sponsorStyle = SponsorStyle.WORDMARK,
            playerName = "SILVA",
            playerNumber = "7",
            dorsalFont = DorsalFontStyle.MODERN_GEOMETRIC,
            sleevePatch = SleevePatch.NONE,
            size = JerseySize.L,
            cut = JerseyCut.SLIM_PLAYER,
            isPreset = true
        ),
        JerseyDesign(
            id = "preset_maranello_heritage",
            title = "Maranello Teamwear",
            category = SportCategory.F1,
            pattern = JerseyPattern.F1_AERO_PANELS,
            collar = CollarType.F1_TECHNICAL,
            sleeveTrim = SleeveTrimType.CONTRAST_CUFF,
            baseColorHex = 0xFF9E1B1E,
            detailColorHex = 0xFF141414,
            collarColorHex = 0xFF141414,
            cuffColorHex = 0xFFF7F6F2,
            crestId = CrestId.SCUDERIA_ROSSO,
            sponsorText = "VELOCE",
            sponsorStyle = SponsorStyle.TELEMETRY,
            playerName = "ROSSO",
            playerNumber = "16",
            dorsalFont = DorsalFontStyle.F1_TECHNICAL,
            sleevePatch = SleevePatch.F1_APEX_FIN,
            size = JerseySize.M,
            cut = JerseyCut.SLIM_PLAYER,
            isPreset = true
        ),
        JerseyDesign(
            id = "preset_silverstone_brg",
            title = "Silverstone Works",
            category = SportCategory.F1,
            pattern = JerseyPattern.SOFT_GRADIENT,
            collar = CollarType.F1_TECHNICAL,
            sleeveTrim = SleeveTrimType.PIPING,
            baseColorHex = 0xFF133829,
            detailColorHex = 0xFFE8E1D1,
            collarColorHex = 0xFF0A1D15,
            cuffColorHex = 0xFFE8E1D1,
            crestId = CrestId.BRITISH_RACING,
            sponsorText = "APEX LABS",
            sponsorStyle = SponsorStyle.TELEMETRY,
            playerName = "VANCE",
            playerNumber = "44",
            dorsalFont = DorsalFontStyle.F1_TECHNICAL,
            sleevePatch = SleevePatch.F1_APEX_FIN,
            size = JerseySize.L,
            cut = JerseyCut.REGULAR_FAN,
            isPreset = true
        )
    )
}

fun Long.toComposeColor(): Color = Color(this)
