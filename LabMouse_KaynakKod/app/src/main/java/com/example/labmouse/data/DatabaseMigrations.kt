
package com.example.labmouse.data

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(
        connection: SQLiteConnection
    ) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ilaclar` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `ad` TEXT NOT NULL,
                `aciklama` TEXT NOT NULL,
                `birim` TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}




val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(
        connection: SQLiteConnection
    ) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `protokoller` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `protokolKodu` TEXT NOT NULL,
                `protokolAdi` TEXT NOT NULL,
                `aciklama` TEXT NOT NULL,
                `baslangicTarihi` TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}



val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(
        connection: SQLiteConnection
    ) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `uygulama_planlari` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `fareId` TEXT NOT NULL,
                `ilacId` INTEGER NOT NULL,
                `protokolId` INTEGER NOT NULL,
                `tarih` TEXT NOT NULL,
                `saat` TEXT NOT NULL,
                `doz` REAL NOT NULL,
                `dozBirimi` TEXT NOT NULL,
                `durum` TEXT NOT NULL,
                FOREIGN KEY(`fareId`)
                    REFERENCES `fareler`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT,
                FOREIGN KEY(`ilacId`)
                    REFERENCES `ilaclar`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT,
                FOREIGN KEY(`protokolId`)
                    REFERENCES `protokoller`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT
            )
            """.trimIndent()
        )

        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_uygulama_planlari_fareId` ON `uygulama_planlari` (`fareId`)"
        )

        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_uygulama_planlari_ilacId` ON `uygulama_planlari` (`ilacId`)"
        )

        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_uygulama_planlari_protokolId` ON `uygulama_planlari` (`protokolId`)"
        )
    }
}



val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `uygulama_gecmisi` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `planId` INTEGER NOT NULL,
                `durum` TEXT NOT NULL,
                `gerceklesmeZamani` TEXT,
                `kayitZamani` TEXT NOT NULL,
                `aciklama` TEXT NOT NULL,
                FOREIGN KEY(`planId`)
                    REFERENCES `uygulama_planlari`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE RESTRICT
            )
            """.trimIndent()
        )

        connection.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_uygulama_gecmisi_planId`
            ON `uygulama_gecmisi` (`planId`)
            """.trimIndent()
        )
    }
}
