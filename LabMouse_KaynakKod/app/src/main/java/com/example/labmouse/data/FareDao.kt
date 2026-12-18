
package com.example.labmouse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface FareDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun fareEkle(fare: FareEntity)

    @Update
    suspend fun fareGuncelle(fare: FareEntity)

    @Delete
    suspend fun fareSil(fare: FareEntity)

    @Query("SELECT * FROM fareler ORDER BY id ASC")
    fun tumFareleriGetir(): Flow<List<FareEntity>>

    @Query("SELECT * FROM fareler WHERE id = :fareId LIMIT 1")
    suspend fun fareGetir(fareId: String): FareEntity?
}
