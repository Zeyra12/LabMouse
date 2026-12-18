
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "uygulama_gecmisi",
    foreignKeys = [
        ForeignKey(
            entity = UygulamaPlaniEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["planId"])
    ]
)
data class UygulamaGecmisiEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val planId: Int,

    val durum: String,

    val gerceklesmeZamani: String?,

    val kayitZamani: String,

    val aciklama: String
)
