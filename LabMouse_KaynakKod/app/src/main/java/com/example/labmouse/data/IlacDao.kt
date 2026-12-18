
package com.example.labmouse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface IlacDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun ilacEkle(ilac: IlacEntity)

    @Update
    suspend fun ilacGuncelle(ilac: IlacEntity)

    @Delete
    suspend fun ilacSil(ilac: IlacEntity)

    @Query("SELECT * FROM ilaclar ORDER BY ad ASC")
    fun tumIlaclariGetir(): Flow<List<IlacEntity>>

    @Query("SELECT * FROM ilaclar WHERE id = :ilacId LIMIT 1")
    suspend fun ilacGetir(ilacId: Int): IlacEntity?
}
