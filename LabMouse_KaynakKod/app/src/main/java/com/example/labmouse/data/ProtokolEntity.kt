
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "protokoller")
data class ProtokolEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val protokolKodu: String,

    val protokolAdi: String,

    val aciklama: String,

    val baslangicTarihi: String
)
