package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxDao {
    @Query("SELECT * FROM taxes ORDER BY dueDate ASC")
    fun getAllTaxes(): Flow<List<Tax>>

    @Query("SELECT COUNT(*) FROM taxes")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTax(tax: Tax)

    @Update
    suspend fun updateTax(tax: Tax)

    @Delete
    suspend fun deleteTax(tax: Tax)

    @Query("SELECT * FROM taxes WHERE id = :id")
    suspend fun getTaxById(id: Long): Tax?
}
