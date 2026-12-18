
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
fun AdminPaneli(
    onCikis: () -> Unit
) {
    val context = LocalContext.current
    val dao = remember(context) {
        LabMouseDatabase.getDatabase(context).kullaniciDao()
    }

    val kullanicilar by remember(dao) {
        dao.tumKullanicilar()
    }.collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    var yeniAd by remember { mutableStateOf("") }
    var yeniParola by remember { mutableStateOf("") }
    var yeniRol by remember {
        mutableStateOf(KullaniciRolu.ARASTIRMACI)
    }

    var sifreHedefi by remember { mutableIntStateOf(-1) }
    var sifirlamaParolasi by remember { mutableStateOf("") }

    var mesaj by remember { mutableStateOf("") }
    var mesgul by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Yönetici Paneli",
                style = MaterialTheme.typography.headlineSmall
            )

            TextButton(
                onClick = onCikis,
                enabled = !mesgul
            ) {
                Text("Çıkış Yap")
            }
        }

        Text("Yeni Kullanıcı Oluştur")

        OutlinedTextField(
            value = yeniAd,
            onValueChange = { yeniAd = it },
            label = { Text("Kullanıcı adı") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Kullanıcı rolü")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = yeniRol == KullaniciRolu.ARASTIRMACI,
                onClick = {
                    yeniRol = KullaniciRolu.ARASTIRMACI
                },
                label = { Text("Araştırmacı") }
            )

            FilterChip(
                selected = yeniRol == KullaniciRolu.PERSONEL,
                onClick = {
                    yeniRol = KullaniciRolu.PERSONEL
                },
                label = { Text("Personel") }
            )
        }

        OutlinedTextField(
            value = yeniParola,
            onValueChange = { yeniParola = it },
            label = { Text("Geçici şifre") },
            visualTransformation =
                PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            enabled = !mesgul,
            modifier = Modifier.fillMaxWidth(),
            onClick = {

                val ad = yeniAd.trim()

                if (!ad.matches(
                        Regex("[A-Za-z0-9._-]{3,30}")
                    )
                ) {
                    mesaj = "Kullanıcı adı 3-30 karakter " +
                            "olmalı; harf, rakam, nokta, " +
                            "alt çizgi veya tire içerebilir."

                } else if (yeniParola.length < 12) {
                    mesaj = "Şifre en az 12 karakter olmalı."

                } else {
                    mesgul = true
                    mesaj = ""

                    scope.launch {
                        try {
                            val olustu = withContext(
                                Dispatchers.IO
                            ) {
                                if (
                                    dao.kullaniciAdiIleGetir(ad)
                                    != null
                                ) {
                                    false
                                } else {
                                    val kayit =
                                        ParolaGuvenligi.parolaOlustur(
                                            yeniParola
                                        )

                                    dao.kullaniciEkle(
                                        KullaniciEntity(
                                            kullaniciAdi = ad,
                                            parolaOzeti = kayit.ozet,
                                            parolaTuzu = kayit.tuz,
                                            rol = yeniRol.name,
                                            aktif = true
                                        )
                                    )
                                    true
                                }
                            }

                            if (olustu) {
                                mesaj = "Kullanıcı oluşturuldu."
                                yeniAd = ""
                                yeniParola = ""
                            } else {
                                mesaj = "Bu kullanıcı adı zaten var."
                            }

                        } catch (e: Exception) {
                            mesaj = "Hesap oluşturulamadı: " +
                                    (e.message ?: "Bilinmeyen hata")
                        } finally {
                            mesgul = false
                        }
                    }
                }
            }
        ) {
            Text("Hesap Oluştur")
        }

        HorizontalDivider()

        Text(
            "Kullanıcılar (${kullanicilar.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (mesaj.isNotBlank()) {
            Text(
                text = mesaj,
                color = MaterialTheme.colorScheme.primary
            )
        }

        kullanicilar.forEach { hesap ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        hesap.kullaniciAdi,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "${hesap.rol} · " +
                                if (hesap.aktif) "Aktif"
                                else "Devre dışı"
                    )

                    if (hesap.rol != KullaniciRolu.ADMIN.name) {

                        OutlinedButton(
                            enabled = !mesgul,
                            onClick = {
                                mesgul = true
                                scope.launch {
                                    try {
                                        withContext(Dispatchers.IO) {
                                            dao.aktiflikGuncelle(
                                                hesap.id,
                                                !hesap.aktif
                                            )
                                        }

                                        mesaj =
                                            if (hesap.aktif)
                                                "Hesap devre dışı bırakıldı."
                                            else
                                                "Hesap etkinleştirildi."

                                    } catch (e: Exception) {
                                        mesaj = "İşlem başarısız."
                                    } finally {
                                        mesgul = false
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (hesap.aktif)
                                    "Devre Dışı Bırak"
                                else
                                    "Etkinleştir"
                            )
                        }

                        TextButton(
                            enabled = !mesgul,
                            onClick = {
                                sifreHedefi =
                                    if (sifreHedefi == hesap.id)
                                        -1
                                    else
                                        hesap.id

                                sifirlamaParolasi = ""
                            }
                        ) {
                            Text("Şifre Sıfırla")
                        }

                        if (sifreHedefi == hesap.id) {

                            OutlinedTextField(
                                value = sifirlamaParolasi,
                                onValueChange = {
                                    sifirlamaParolasi = it
                                },
                                label = {
                                    Text("Yeni geçici şifre")
                                },
                                visualTransformation =
                                    PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                enabled = !mesgul,
                                onClick = {

                                    if (
                                        sifirlamaParolasi.length < 12
                                    ) {
                                        mesaj =
                                            "Yeni şifre en az 12 " +
                                                    "karakter olmalı."
                                    } else {
                                        mesgul = true

                                        scope.launch {
                                            try {
                                                withContext(
                                                    Dispatchers.IO
                                                ) {
                                                    val kayit =
                                                        ParolaGuvenligi
                                                            .parolaOlustur(
                                                                sifirlamaParolasi
                                                            )

                                                    dao.parolaGuncelle(
                                                        hesap.id,
                                                        kayit.ozet,
                                                        kayit.tuz
                                                    )
                                                }

                                                mesaj =
                                                    "Şifre güncellendi."
                                                sifirlamaParolasi = ""
                                                sifreHedefi = -1

                                            } catch (e: Exception) {
                                                mesaj =
                                                    "Şifre güncellenemedi."
                                            } finally {
                                                mesgul = false
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text("Yeni Şifreyi Kaydet")
                            }
                        }
                    }
                }
            }
        }
    }
}
