
package com.example.labmouse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.labmouse.data.KullaniciEntity
import com.example.labmouse.data.LabMouseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GirisKapisi(
    icerik: @Composable (KullaniciEntity) -> Unit
) {
    val context = LocalContext.current
    val database = remember(context) {
        LabMouseDatabase.getDatabase(context)
    }
    val dao = database.kullaniciDao()
    val scope = rememberCoroutineScope()

    var yukleniyor by remember { mutableStateOf(true) }
    var ilkKurulum by remember { mutableStateOf(false) }
    var girisYapan by remember {
        mutableStateOf<KullaniciEntity?>(null)
    }

    var kullaniciAdi by remember { mutableStateOf("") }
    var parola by remember { mutableStateOf("") }
    var parolaTekrar by remember { mutableStateOf("") }
    var seciliRol by remember {
        mutableStateOf(KullaniciRolu.ADMIN)
    }

    var hata by remember { mutableStateOf("") }
    var islemYapiliyor by remember { mutableStateOf(false) }

    LaunchedEffect(database) {
        try {
            val sayi = withContext(Dispatchers.IO) {
                dao.kullaniciSayisi()
            }
            ilkKurulum = sayi == 0
            hata = ""
        } catch (e: Exception) {
            hata = "Veritabanı açılamadı: ${e.message}"
        } finally {
            yukleniyor = false
        }
    }

    val aktifKullanici = girisYapan


    if (aktifKullanici != null) {

        val cikisYap = {
            girisYapan = null
            kullaniciAdi = ""
            parola = ""
            parolaTekrar = ""
            seciliRol = KullaniciRolu.ADMIN
            hata = ""
        }

        if (aktifKullanici.rol == KullaniciRolu.ADMIN.name) {

            AdminPaneli(
                onCikis = cikisYap
            )

        } else {

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${aktifKullanici.kullaniciAdi} " +
                                "(${aktifKullanici.rol})"
                    )

                    TextButton(
                        onClick = cikisYap
                    ) {
                        Text("Çıkış Yap")
                    }
                }

                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    icerik(aktifKullanici)
                }
            }
        }

    } else if (yukleniyor) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator()
        }

    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "LabMouse",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = if (ilkKurulum)
                    "İlk Yönetici Hesabını Oluştur"
                else
                    "Laboratuvar Girişi",
                style = MaterialTheme.typography.titleLarge
            )

            if (!ilkKurulum) {

                Text("Giriş türünü seç")

                KullaniciRolu.entries.forEach { rol ->

                    OutlinedButton(
                        onClick = {
                            seciliRol = rol
                            hata = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (seciliRol == rol)
                                "✓ ${rol.gorunenAd}"
                            else
                                rol.gorunenAd
                        )
                    }
                }
            }

            OutlinedTextField(
                value = kullaniciAdi,
                onValueChange = { kullaniciAdi = it },
                label = { Text("Kullanıcı adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = parola,
                onValueChange = { parola = it },
                label = { Text("Şifre") },
                visualTransformation =
                    PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (ilkKurulum) {

                OutlinedTextField(
                    value = parolaTekrar,
                    onValueChange = { parolaTekrar = it },
                    label = { Text("Şifre tekrar") },
                    visualTransformation =
                        PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (hata.isNotEmpty()) {
                Text(
                    text = hata,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !islemYapiliyor,
                onClick = {

                    val ad = kullaniciAdi.trim()

                    if (ad.length < 3) {
                        hata = "Kullanıcı adı en az 3 karakter olmalı."

                    } else if (parola.length < 12) {
                        hata = "Şifre en az 12 karakter olmalı."

                    } else if (
                        ilkKurulum && parola != parolaTekrar
                    ) {
                        hata = "Şifreler eşleşmiyor."

                    } else {
                        hata = ""
                        islemYapiliyor = true

                        scope.launch {
                            try {
                                if (ilkKurulum) {

                                    val admin = withContext(
                                        Dispatchers.IO
                                    ) {
                                        check(
                                            dao.kullaniciSayisi() == 0
                                        ) {
                                            "İlk yönetici zaten oluşturulmuş."
                                        }

                                        val kayit =
                                            ParolaGuvenligi.parolaOlustur(
                                                parola
                                            )

                                        val yeniAdmin =
                                            KullaniciEntity(
                                                kullaniciAdi = ad,
                                                parolaOzeti = kayit.ozet,
                                                parolaTuzu = kayit.tuz,
                                                rol = KullaniciRolu.ADMIN.name,
                                                aktif = true
                                            )

                                        val id = dao.kullaniciEkle(
                                            yeniAdmin
                                        )

                                        yeniAdmin.copy(
                                            id = id.toInt()
                                        )
                                    }


                                    parola = ""
                                    parolaTekrar = ""
                                    ilkKurulum = false
                                    girisYapan = admin


                                } else {

                                    val sonuc = withContext(
                                        Dispatchers.IO
                                    ) {
                                        val hesap =
                                            dao.kullaniciAdiIleGetir(ad)

                                        if (
                                            hesap != null &&
                                            hesap.aktif &&
                                            hesap.rol == seciliRol.name &&
                                            ParolaGuvenligi.parolaDogruMu(
                                                parola,
                                                hesap.parolaOzeti,
                                                hesap.parolaTuzu
                                            )
                                        ) {
                                            hesap
                                        } else {
                                            null
                                        }
                                    }

                                    if (sonuc == null) {
                                        hata =
                                            "Kullanıcı adı, şifre veya giriş türü hatalı."
                                    } else {
                                        parola = ""
                                        girisYapan = sonuc
                                    }
                                }

                            } catch (e: Exception) {
                                hata = "İşlem başarısız: ${e.message}"

                            } finally {
                                islemYapiliyor = false
                            }
                        }
                    }
                }
            ) {
                if (islemYapiliyor) {
                    Text("İşlem yapılıyor...")
                } else {
                    Text(
                        if (ilkKurulum)
                            "Yönetici Hesabını Oluştur"
                        else
                            "Giriş Yap"
                    )
                }
            }
        }
    }
}


