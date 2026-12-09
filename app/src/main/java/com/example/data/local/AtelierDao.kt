package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AtelierDao {
    @Query("SELECT * FROM saved_designs ORDER BY isPreset ASC, updatedAt DESC")
    fun observeSavedDesigns(): Flow<List<SavedDesignEntity>>

    @Query("SELECT COUNT(*) FROM saved_designs")
    suspend fun getSavedDesignCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedDesign(design: SavedDesignEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllSavedDesigns(designs: List<SavedDesignEntity>)

    @Query("DELETE FROM saved_designs WHERE id = :id AND isPreset = 0")
    suspend fun deleteCustomDesign(id: String)

    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateCartQuantity(id: String, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}
