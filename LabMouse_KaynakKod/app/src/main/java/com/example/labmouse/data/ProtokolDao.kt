
package com.example.labmouse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface ProtokolDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun protokolEkle(protokol: ProtokolEntity)

    @Update
    suspend fun protokolGuncelle(protokol: ProtokolEntity)

    @Delete
    suspend fun protokolSil(protokol: ProtokolEntity)

    @Query("SELECT * FROM protokoller ORDER BY baslangicTarihi DESC")
    fun tumProtokolleriGetir(): Flow<List<ProtokolEntity>>

    @Query("SELECT * FROM protokoller WHERE id = :protokolId LIMIT 1")
    suspend fun protokolGetir(protokolId: Int): ProtokolEntity?

    @Query("SELECT COUNT(*) FROM protokoller WHERE protokolKodu = :kod")
    suspend fun protokolKoduVarMi(kod: String): Int
}
