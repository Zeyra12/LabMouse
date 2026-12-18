
package com.example.labmouse.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UygulamaGecmisiDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun gecmisEkle(kayit: UygulamaGecmisiEntity)

    @Query(
        "SELECT * FROM uygulama_gecmisi " +
                "ORDER BY kayitZamani DESC, id DESC"
    )
    fun tumGecmisiGetir(): Flow<List<UygulamaGecmisiEntity>>

    @Query(
        "SELECT * FROM uygulama_gecmisi " +
                "WHERE planId = :planId " +
                "ORDER BY kayitZamani DESC, id DESC"
    )
    fun planinGecmisiniGetir(
        planId: Int
    ): Flow<List<UygulamaGecmisiEntity>>

    @Query(
        "SELECT * FROM uygulama_planlari " +
                "WHERE id = :planId LIMIT 1"
    )
    suspend fun planGetir(planId: Int): UygulamaPlaniEntity?

    @Query(
        "UPDATE uygulama_planlari " +
                "SET durum = :yeniDurum " +
                "WHERE id = :planId AND durum = 'Bekliyor'"
    )
    suspend fun planDurumunuDegistir(
        planId: Int,
        yeniDurum: String
    ): Int

    @Transaction
    suspend fun uygulamaSonucunuKaydet(
        planId: Int,
        yeniDurum: String,
        gerceklesmeZamani: String?,
        kayitZamani: String,
        aciklama: String
    ) {
        require(yeniDurum == "Uygulandı" || yeniDurum == "Atlandı") {
            "Geçersiz uygulama durumu"
        }

        val plan = planGetir(planId)
            ?: throw IllegalArgumentException("Uygulama planı bulunamadı")

        require(plan.durum == "Bekliyor") {
            "Bu plan daha önce sonuçlandırılmış"
        }

        if (yeniDurum == "Uygulandı") {
            require(!gerceklesmeZamani.isNullOrBlank()) {
                "Gerçekleşme zamanı gerekli"
            }
        }

        check(planDurumunuDegistir(planId, yeniDurum) == 1) {
            "Plan güncellenemedi"
        }

        gecmisEkle(
            UygulamaGecmisiEntity(
                planId = planId,
                durum = yeniDurum,
                gerceklesmeZamani =
                    if (yeniDurum == "Uygulandı") gerceklesmeZamani else null,
                kayitZamani = kayitZamani,
                aciklama = aciklama
            )
        )
    }
}
