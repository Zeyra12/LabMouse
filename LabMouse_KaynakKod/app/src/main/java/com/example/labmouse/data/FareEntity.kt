
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fareler")
data class FareEntity(
    @PrimaryKey
    val id: String,

    val grup: String,

    val agirlik: Double
)
