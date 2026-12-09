package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AtelierDao
import com.example.data.local.CartItemEntity
import com.example.data.local.SavedDesignEntity
import com.example.data.model.AtelierCatalog
import com.example.data.model.CartItem
import com.example.data.model.JerseyDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.atelierDataStore: DataStore<Preferences> by preferencesDataStore(name = "atelier_prefs")

class AtelierRepository(
    private val dao: AtelierDao,
    private val context: Context
) {
    private val darkThemeKey = booleanPreferencesKey("is_dark_theme")

    val isDarkTheme: Flow<Boolean> = context.atelierDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.atelierDataStore.edit { prefs ->
            prefs[darkThemeKey] = isDark
        }
    }

    val savedDesigns: Flow<List<JerseyDesign>> = dao.observeSavedDesigns().map { list ->
        list.map { it.toDomain() }
    }

    val cartItems: Flow<List<CartItem>> = dao.observeCartItems().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensurePresetsSeeded() {
        if (dao.getSavedDesignCount() == 0) {
            dao.insertAllSavedDesigns(
                AtelierCatalog.preloadedDesigns.map { SavedDesignEntity.fromDomain(it) }
            )
        }
    }

    suspend fun saveCustomDesign(design: JerseyDesign) {
        val customCopy = design.copy(
            isPreset = false,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertSavedDesign(SavedDesignEntity.fromDomain(customCopy))
    }

    suspend fun deleteCustomDesign(id: String) {
        dao.deleteCustomDesign(id)
    }

    suspend fun addToCart(design: JerseyDesign) {
        val item = CartItem(design = design.copy(), quantity = 1)
        dao.upsertCartItem(CartItemEntity.fromDomain(item))
    }

    suspend fun updateCartQuantity(id: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(id)
        } else {
            dao.updateCartQuantity(id, quantity)
        }
    }

    suspend fun removeCartItem(id: String) {
        dao.deleteCartItem(id)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }
}
