
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "uygulama_planlari",

    foreignKeys = [
        ForeignKey(
            entity = FareEntity::class,
            parentColumns = ["id"],
            childColumns = ["fareId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = IlacEntity::class,
            parentColumns = ["id"],
            childColumns = ["ilacId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ProtokolEntity::class,
            parentColumns = ["id"],
            childColumns = ["protokolId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["fareId"]),
        Index(value = ["ilacId"]),
        Index(value = ["protokolId"])
    ]
)
data class UygulamaPlaniEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val fareId: String,

    val ilacId: Int,

    val protokolId: Int,

    val tarih: String,

    val saat: String,

    val doz: Double,

    val dozBirimi: String,

    val durum: String = "Bekliyor"
)
