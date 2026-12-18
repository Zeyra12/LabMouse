
package com.example.labmouse

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.labmouse.data.LabMouseDatabase
import com.example.labmouse.data.UygulamaPlaniEntity
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object HatirlaticiYoneticisi {

    private fun alarmIntent(
        context: Context,
        planId: Int
    ): PendingIntent {

        val intent = Intent(
            context,
            BildirimReceiver::class.java
        ).apply {
            putExtra("planId", planId)
        }

        return PendingIntent.getBroadcast(
            context,
            planId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    // Yeni plan için hatırlatıcı kurar
    fun hatirlaticiKur(
        context: Context,
        plan: UygulamaPlaniEntity
    ) {
        if (
            plan.id <= 0 ||
            plan.durum != "Bekliyor"
        ) return

        val planZamani = runCatching {
            LocalDateTime.of(
                LocalDate.parse(plan.tarih),
                LocalTime.parse(plan.saat)
            )
        }.getOrNull() ?: return

        val zamanMillis = planZamani
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        if (zamanMillis <= System.currentTimeMillis()) {
            return
        }

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            zamanMillis,
            alarmIntent(context, plan.id)
        )
    }

    // Plan silinince veya tamamlanınca
    // hatırlatıcıyı iptal eder
    fun hatirlaticiIptal(
        context: Context,
        planId: Int
    ) {
        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.cancel(
            alarmIntent(context, planId)
        )
    }

    // Telefon yeniden başladığında veya
    // uygulama açıldığında alarmları tekrar kurar
    suspend fun tumBekleyenHatirlaticilariKur(
        context: Context
    ): Int {

        val database = LabMouseDatabase.getDatabase(
            context.applicationContext
        )

        val planlar = database
            .uygulamaPlaniDao()
            .tumPlanlariGetir()
            .first()

        var kurulanSayisi = 0

        planlar.forEach { plan ->

            if (plan.durum == "Bekliyor") {

                val planZamani = runCatching {
                    LocalDateTime.of(
                        LocalDate.parse(plan.tarih),
                        LocalTime.parse(plan.saat)
                    )
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                }.getOrNull()

                if (
                    planZamani != null &&
                    planZamani > System.currentTimeMillis()
                ) {
                    hatirlaticiKur(context, plan)
                    kurulanSayisi++
                }
            }
        }

        return kurulanSayisi
    }
}
