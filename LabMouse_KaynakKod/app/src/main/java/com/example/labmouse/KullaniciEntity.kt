
package com.example.labmouse.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kullanicilar",
    indices = [
        Index(
            value = ["kullaniciAdi"],
            unique = true
        )
    ]
)
data class KullaniciEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val kullaniciAdi: String,

    val parolaOzeti: String,

    val parolaTuzu: String,

    val rol: String,

    val aktif: Boolean = true
)
