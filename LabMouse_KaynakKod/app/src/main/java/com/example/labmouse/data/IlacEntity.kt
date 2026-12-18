
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ilaclar")
data class IlacEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val ad: String,

    val aciklama: String,

    val birim: String
)
