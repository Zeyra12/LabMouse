
package com.example.labmouse

enum class KullaniciRolu(
    val gorunenAd: String
) {
    ADMIN("Yönetici"),
    ARASTIRMACI("Araştırmacı"),
    PERSONEL("Personel")
}

enum class Yetki {
    KULLANICI_YONET,
    FARE_YONET,
    ILAC_YONET,
    PROTOKOL_YONET,
    PLAN_OLUSTUR,
    PLAN_GORUNTULE,
    PLAN_SONUCLANDIR,
    GECMIS_GORUNTULE
}

fun yetkisiVar(
    rol: KullaniciRolu,
    yetki: Yetki
): Boolean {

    return when (rol) {

        KullaniciRolu.ADMIN -> {
            yetki == Yetki.KULLANICI_YONET ||
                    yetki == Yetki.PLAN_GORUNTULE ||
                    yetki == Yetki.GECMIS_GORUNTULE
        }

        KullaniciRolu.ARASTIRMACI -> {
            yetki == Yetki.FARE_YONET ||
                    yetki == Yetki.ILAC_YONET ||
                    yetki == Yetki.PROTOKOL_YONET ||
                    yetki == Yetki.PLAN_OLUSTUR ||
                    yetki == Yetki.PLAN_GORUNTULE ||
                    yetki == Yetki.GECMIS_GORUNTULE
        }

        KullaniciRolu.PERSONEL -> {
            yetki == Yetki.PLAN_GORUNTULE ||
                    yetki == Yetki.PLAN_SONUCLANDIR ||
                    yetki == Yetki.GECMIS_GORUNTULE
        }
    }
}


