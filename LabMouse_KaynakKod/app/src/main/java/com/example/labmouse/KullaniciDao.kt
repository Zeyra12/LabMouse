
package com.example.labmouse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KullaniciDao {

    @Insert
    suspend fun kullaniciEkle(
        kullanici: KullaniciEntity
    ): Long

    @Query(
        "SELECT * FROM kullanicilar ORDER BY kullaniciAdi ASC"
    )
    fun tumKullanicilar(): Flow<List<KullaniciEntity>>

    @Query(
        "SELECT * FROM kullanicilar WHERE kullaniciAdi = :kullaniciAdi LIMIT 1"
    )
    suspend fun kullaniciAdiIleGetir(
        kullaniciAdi: String
    ): KullaniciEntity?

    @Query(
        "SELECT * FROM kullanicilar WHERE id = :id LIMIT 1"
    )
    suspend fun kullaniciGetir(
        id: Int
    ): KullaniciEntity?

    @Query(
        "UPDATE kullanicilar SET parolaOzeti = :parolaOzeti, parolaTuzu = :parolaTuzu WHERE id = :id"
    )
    suspend fun parolaGuncelle(
        id: Int,
        parolaOzeti: String,
        parolaTuzu: String
    )

    @Query(
        "UPDATE kullanicilar SET aktif = :aktif WHERE id = :id"
    )
    suspend fun aktiflikGuncelle(
        id: Int,
        aktif: Boolean
    )


    @Query("SELECT COUNT(*) FROM kullanicilar")
    suspend fun kullaniciSayisi(): Int

}

