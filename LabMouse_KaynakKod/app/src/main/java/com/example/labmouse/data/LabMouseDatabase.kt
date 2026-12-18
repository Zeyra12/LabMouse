
package com.example.labmouse.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FareEntity::class,
        IlacEntity::class,
        ProtokolEntity::class,
        UygulamaPlaniEntity::class,
        UygulamaGecmisiEntity::class,
        KullaniciEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class LabMouseDatabase : RoomDatabase() {

    abstract fun fareDao(): FareDao

    abstract fun ilacDao(): IlacDao

    abstract fun protokolDao(): ProtokolDao

    abstract fun uygulamaPlaniDao(): UygulamaPlaniDao

    abstract fun uygulamaGecmisiDao(): UygulamaGecmisiDao
    abstract fun kullaniciDao(): KullaniciDao

    companion object {

        @Volatile
        private var INSTANCE: LabMouseDatabase? = null

        fun getDatabase(context: Context): LabMouseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LabMouseDatabase::class.java,
                    "labmouse_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
