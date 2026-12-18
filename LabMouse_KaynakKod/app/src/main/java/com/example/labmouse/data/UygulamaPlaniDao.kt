
package com.example.labmouse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface UygulamaPlaniDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun planEkle(plan: UygulamaPlaniEntity): Long


    @Update
    suspend fun planGuncelle(plan: UygulamaPlaniEntity)

    @Delete
    suspend fun planSil(plan: UygulamaPlaniEntity)

    @Query(
        """
        SELECT * FROM uygulama_planlari
        ORDER BY tarih ASC, saat ASC
        """
    )
    fun tumPlanlariGetir(): Flow<List<UygulamaPlaniEntity>>

    @Query(
        """
        SELECT * FROM uygulama_planlari
        WHERE id = :planId
        LIMIT 1
        """
    )
    suspend fun planGetir(
        planId: Int
    ): UygulamaPlaniEntity?

    @Query(
        """
        SELECT * FROM uygulama_planlari
        WHERE fareId = :fareId
        ORDER BY tarih ASC, saat ASC
        """
    )
    fun fareninPlanlariniGetir(
        fareId: String
    ): Flow<List<UygulamaPlaniEntity>>

    @Query(
        """
        SELECT * FROM uygulama_planlari
        WHERE tarih = :tarih
        ORDER BY saat ASC
        """
    )
    fun tariheGorePlanlariGetir(
        tarih: String
    ): Flow<List<UygulamaPlaniEntity>>

    @Query(
        """
        UPDATE uygulama_planlari
        SET durum = :yeniDurum
        WHERE id = :planId
        """
    )
    suspend fun planDurumunuGuncelle(
        planId: Int,
        yeniDurum: String
    )
}
