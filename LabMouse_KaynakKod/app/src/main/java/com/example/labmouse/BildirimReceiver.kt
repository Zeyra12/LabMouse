
package com.example.labmouse

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.example.labmouse.data.LabMouseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BildirimReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        val planId = intent.getIntExtra("planId", -1)
        if (planId == -1) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database =
                    LabMouseDatabase.getDatabase(appContext)

                val plan =
                    database.uygulamaPlaniDao()
                        .planGetir(planId)

                // Silinmiş veya tamamlanmış planlara
                // bildirim gönderme.
                if (plan != null &&
                    plan.durum == "Bekliyor"
                ) {
                    bildirimGoster(
                        appContext,
                        plan.id,
                        plan.fareId
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun bildirimGoster(
        context: Context,
        planId: Int,
        fareId: String
    ) {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val kanalId = "labmouse_hatirlatmalar"

        val yonetici = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        val kanal = NotificationChannel(
            kanalId,
            "LabMouse Hatırlatmaları",
            NotificationManager.IMPORTANCE_HIGH
        )

        yonetici.createNotificationChannel(kanal)

        val acilisIntent = Intent(
            context,
            MainActivity::class.java
        )

        val acilisPendingIntent = PendingIntent.getActivity(
            context,
            planId,
            acilisIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val bildirim = Notification.Builder(
            context,
            kanalId
        )
            .setSmallIcon(
                android.R.drawable.ic_dialog_info
            )
            .setContentTitle(
                "LabMouse - Uygulama Hatırlatıcısı"
            )
            .setContentText(
                "$fareId için planlanan uygulama zamanı geldi."
            )
            .setContentIntent(acilisPendingIntent)
            .setAutoCancel(true)
            .build()

        yonetici.notify(planId, bildirim)
    }
}


