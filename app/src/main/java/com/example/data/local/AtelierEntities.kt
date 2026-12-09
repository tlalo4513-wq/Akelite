package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CartItem
import com.example.data.model.CollarType
import com.example.data.model.CrestId
import com.example.data.model.DorsalFontStyle
import com.example.data.model.JerseyCut
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyPattern
import com.example.data.model.JerseySize
import com.example.data.model.LogoPlacement
import com.example.data.model.SleevePatch
import com.example.data.model.SleeveTrimType
import com.example.data.model.SponsorStyle
import com.example.data.model.SportCategory

@Entity(tableName = "saved_designs")
data class SavedDesignEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val pattern: String,
    val collar: String,
    val sleeveTrim: String,
    val baseColorHex: Long,
    val detailColorHex: Long,
    val collarColorHex: Long,
    val cuffColorHex: Long,
    val crestId: String,
    val customLogoUri: String?,
    val logoPlacement: String,
    val logoScale: Float,
    val sponsorText: String,
    val sponsorStyle: String,
    val playerName: String,
    val playerNumber: String,
    val dorsalFont: String,
    val sleevePatch: String,
    val size: String,
    val cut: String,
    val isPreset: Boolean,
    val updatedAt: Long
) {
    fun toDomain(): JerseyDesign = JerseyDesign(
        id = id,
        title = title,
        category = runCatching { SportCategory.valueOf(category) }.getOrDefault(SportCategory.FOOTBALL),
        pattern = runCatching { JerseyPattern.valueOf(pattern) }.getOrDefault(JerseyPattern.SOLID),
        collar = runCatching { CollarType.valueOf(collar) }.getOrDefault(CollarType.CREW),
        sleeveTrim = runCatching { SleeveTrimType.valueOf(sleeveTrim) }.getOrDefault(SleeveTrimType.PIPING),
        baseColorHex = baseColorHex,
        detailColorHex = detailColorHex,
        collarColorHex = collarColorHex,
        cuffColorHex = cuffColorHex,
        crestId = runCatching { CrestId.valueOf(crestId) }.getOrDefault(CrestId.ATELIER_FC),
        customLogoUri = customLogoUri,
        logoPlacement = runCatching { LogoPlacement.valueOf(logoPlacement) }.getOrDefault(LogoPlacement.LEFT_CHEST),
        logoScale = logoScale,
        sponsorText = sponsorText,
        sponsorStyle = runCatching { SponsorStyle.valueOf(sponsorStyle) }.getOrDefault(SponsorStyle.WORDMARK),
        playerName = playerName,
        playerNumber = playerNumber,
        dorsalFont = runCatching { DorsalFontStyle.valueOf(dorsalFont) }.getOrDefault(DorsalFontStyle.CLASSIC),
        sleevePatch = runCatching { SleevePatch.valueOf(sleevePatch) }.getOrDefault(SleevePatch.NONE),
        size = runCatching { JerseySize.valueOf(size) }.getOrDefault(JerseySize.M),
        cut = runCatching { JerseyCut.valueOf(cut) }.getOrDefault(JerseyCut.REGULAR_FAN),
        isPreset = isPreset,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(design: JerseyDesign): SavedDesignEntity = SavedDesignEntity(
            id = design.id,
            title = design.title,
            category = design.category.name,
            pattern = design.pattern.name,
            collar = design.collar.name,
            sleeveTrim = design.sleeveTrim.name,
            baseColorHex = design.baseColorHex,
            detailColorHex = design.detailColorHex,
            collarColorHex = design.collarColorHex,
            cuffColorHex = design.cuffColorHex,
            crestId = design.crestId.name,
            customLogoUri = design.customLogoUri,
            logoPlacement = design.logoPlacement.name,
            logoScale = design.logoScale,
            sponsorText = design.sponsorText,
            sponsorStyle = design.sponsorStyle.name,
            playerName = design.playerName,
            playerNumber = design.playerNumber,
            dorsalFont = design.dorsalFont.name,
            sleevePatch = design.sleevePatch.name,
            size = design.size.name,
            cut = design.cut.name,
            isPreset = design.isPreset,
            updatedAt = design.updatedAt
        )
    }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val designId: String,
    val title: String,
    val category: String,
    val pattern: String,
    val collar: String,
    val sleeveTrim: String,
    val baseColorHex: Long,
    val detailColorHex: Long,
    val collarColorHex: Long,
    val cuffColorHex: Long,
    val crestId: String,
    val customLogoUri: String?,
    val logoPlacement: String,
    val logoScale: Float,
    val sponsorText: String,
    val sponsorStyle: String,
    val playerName: String,
    val playerNumber: String,
    val dorsalFont: String,
    val sleevePatch: String,
    val size: String,
    val cut: String,
    val quantity: Int,
    val addedAt: Long
) {
    fun toDomain(): CartItem = CartItem(
        id = id,
        design = JerseyDesign(
            id = designId,
            title = title,
            category = runCatching { SportCategory.valueOf(category) }.getOrDefault(SportCategory.FOOTBALL),
            pattern = runCatching { JerseyPattern.valueOf(pattern) }.getOrDefault(JerseyPattern.SOLID),
            collar = runCatching { CollarType.valueOf(collar) }.getOrDefault(CollarType.CREW),
            sleeveTrim = runCatching { SleeveTrimType.valueOf(sleeveTrim) }.getOrDefault(SleeveTrimType.PIPING),
            baseColorHex = baseColorHex,
            detailColorHex = detailColorHex,
            collarColorHex = collarColorHex,
            cuffColorHex = cuffColorHex,
            crestId = runCatching { CrestId.valueOf(crestId) }.getOrDefault(CrestId.ATELIER_FC),
            customLogoUri = customLogoUri,
            logoPlacement = runCatching { LogoPlacement.valueOf(logoPlacement) }.getOrDefault(LogoPlacement.LEFT_CHEST),
            logoScale = logoScale,
            sponsorText = sponsorText,
            sponsorStyle = runCatching { SponsorStyle.valueOf(sponsorStyle) }.getOrDefault(SponsorStyle.WORDMARK),
            playerName = playerName,
            playerNumber = playerNumber,
            dorsalFont = runCatching { DorsalFontStyle.valueOf(dorsalFont) }.getOrDefault(DorsalFontStyle.CLASSIC),
            sleevePatch = runCatching { SleevePatch.valueOf(sleevePatch) }.getOrDefault(SleevePatch.NONE),
            size = runCatching { JerseySize.valueOf(size) }.getOrDefault(JerseySize.M),
            cut = runCatching { JerseyCut.valueOf(cut) }.getOrDefault(JerseyCut.REGULAR_FAN)
        ),
        quantity = quantity,
        addedAt = addedAt
    )

    companion object {
        fun fromDomain(item: CartItem): CartItemEntity {
            val d = item.design
            return CartItemEntity(
                id = item.id,
                designId = d.id,
                title = d.title,
                category = d.category.name,
                pattern = d.pattern.name,
                collar = d.collar.name,
                sleeveTrim = d.sleeveTrim.name,
                baseColorHex = d.baseColorHex,
                detailColorHex = d.detailColorHex,
                collarColorHex = d.collarColorHex,
                cuffColorHex = d.cuffColorHex,
                crestId = d.crestId.name,
                customLogoUri = d.customLogoUri,
                logoPlacement = d.logoPlacement.name,
                logoScale = d.logoScale,
                sponsorText = d.sponsorText,
                sponsorStyle = d.sponsorStyle.name,
                playerName = d.playerName,
                playerNumber = d.playerNumber,
                dorsalFont = d.dorsalFont.name,
                sleevePatch = d.sleevePatch.name,
                size = d.size.name,
                cut = d.cut.name,
                quantity = item.quantity,
                addedAt = item.addedAt
            )
        }
    }
}
