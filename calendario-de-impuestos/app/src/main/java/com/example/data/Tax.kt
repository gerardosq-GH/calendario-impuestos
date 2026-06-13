package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "taxes")
data class Tax(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double,
    val dueDate: String, // format: YYYY-MM-DD
    val category: String, // e.g., Servicios, Impuestos Públicos, Tasas, Tarjeta, Licencia, etc.
    val isPaid: Boolean = false,
    val note: String = ""
)
