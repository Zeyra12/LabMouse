
package com.example.labmouse

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class TelefonBaslangicReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            intent.action != Intent.ACTION_BOOT_COMPLETED
        ) {
            return
        }

        val pendingResult = goAsync()

        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(8000L) {
                    val sayi =
                        HatirlaticiYoneticisi
                            .tumBekleyenHatirlaticilariKur(
                                appContext
                            )

                    Log.d(
                        "LabMouseAlarm",
                        "Yeniden kurulan alarm sayısı: $sayi"
                    )
                }

            } catch (e: Exception) {

                Log.e(
                    "LabMouseAlarm",
                    "Alarm yenileme hatası",
                    e
                )

            } finally {
                pendingResult.finish()
            }
        }
    }
}
