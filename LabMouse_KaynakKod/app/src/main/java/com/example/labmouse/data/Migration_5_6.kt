
package com.example.labmouse.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_5_6 = object : Migration(5, 6) {

    override fun migrate(
        db: SupportSQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `kullanicilar` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `kullaniciAdi` TEXT NOT NULL,
                `parolaOzeti` TEXT NOT NULL,
                `parolaTuzu` TEXT NOT NULL,
                `rol` TEXT NOT NULL,
                `aktif` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
            `index_kullanicilar_kullaniciAdi`
            ON `kullanicilar` (`kullaniciAdi`)
            """.trimIndent()
        )
    }
}


