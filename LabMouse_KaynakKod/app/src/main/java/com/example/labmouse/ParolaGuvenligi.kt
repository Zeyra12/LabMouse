
package com.example.labmouse

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object ParolaGuvenligi {

    private const val ITERASYON = 210_000
    private const val ANAHTAR_BIT = 256
    private const val SALT_BYTE = 16

    data class ParolaKaydi(
        val ozet: String,
        val tuz: String
    )

    private fun ozetUret(
        parola: String,
        tuz: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec(
            parola.toCharArray(),
            tuz,
            ITERASYON,
            ANAHTAR_BIT
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2withHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun parolaOlustur(parola: String): ParolaKaydi {

        val tuz = ByteArray(SALT_BYTE)
        SecureRandom().nextBytes(tuz)

        val ozet = ozetUret(parola, tuz)

        return ParolaKaydi(
            ozet = Base64.encodeToString(
                ozet,
                Base64.NO_WRAP
            ),
            tuz = Base64.encodeToString(
                tuz,
                Base64.NO_WRAP
            )
        )
    }

    fun parolaDogruMu(
        parola: String,
        kayitliOzet: String,
        kayitliTuz: String
    ): Boolean {

        return runCatching {

            val tuz = Base64.decode(
                kayitliTuz,
                Base64.NO_WRAP
            )

            val beklenen = Base64.decode(
                kayitliOzet,
                Base64.NO_WRAP
            )

            val hesaplanan = ozetUret(parola, tuz)

            MessageDigest.isEqual(
                beklenen,
                hesaplanan
            )

        }.getOrDefault(false)
    }
}


