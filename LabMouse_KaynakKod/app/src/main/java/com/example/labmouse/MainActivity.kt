

package com.example.labmouse

import androidx.compose.foundation.horizontalScroll
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.example.labmouse.data.UygulamaGecmisiEntity

import com.example.labmouse.data.ProtokolEntity
import java.time.LocalDate



import androidx.compose.ui.platform.LocalContext
import com.example.labmouse.data.FareEntity
import com.example.labmouse.data.LabMouseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import com.example.labmouse.data.IlacEntity



import com.example.labmouse.data.UygulamaPlaniEntity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import java.time.LocalTime


import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu

data class Fare(
    val id: String,
    val grup: String,
    val agirlik: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setContent {
            LabMouseTema {

                GirisKapisi { kullanici ->
                    LabMouseUygulamasi(
                        rol = KullaniciRolu.valueOf(kullanici.rol)
                    )
                }

            }
        }

    }
}


@Composable

fun LabMouseUygulamasi(rol: KullaniciRolu) {



    val fareYonetebilir = yetkisiVar(
        rol,
        Yetki.FARE_YONET
    )

    val ilacYonetebilir = yetkisiVar(
        rol,
        Yetki.ILAC_YONET
    )

    val protokolYonetebilir = yetkisiVar(
        rol,
        Yetki.PROTOKOL_YONET
    )

    val planOlusturabilir = yetkisiVar(
        rol,
        Yetki.PLAN_OLUSTUR
    )

    val planSonuclandirabilir = yetkisiVar(
        rol,
        Yetki.PLAN_SONUCLANDIR
    )



    var seciliSayfa by remember {
        mutableStateOf("Ana Sayfa")
    }


    LaunchedEffect(rol, seciliSayfa) {
        if (
            !fareYonetebilir &&
            seciliSayfa == "Fareler"
        ) {
            seciliSayfa = "Ana Sayfa"
        }

        if (
            !ilacYonetebilir &&
            seciliSayfa == "İlaçlar"
        ) {
            seciliSayfa = "Ana Sayfa"
        }
    }


    val context = LocalContext.current

    val database = remember(context) {
        LabMouseDatabase.getDatabase(context)
    }


    LaunchedEffect(database) {

        kotlinx.coroutines.withContext(Dispatchers.IO) {

            try {
                HatirlaticiYoneticisi
                    .tumBekleyenHatirlaticilariKur(context)

            } catch (e: Exception) {
                android.util.Log.e(
                    "LabMouseAlarm",
                    "Uygulama açılışında alarm hatası",
                    e
                )
            }
        }
    }



    val fareDao = remember(database) {
        database.fareDao()
    }



    val ilacDao = remember(database) {
        database.ilacDao()
    }

    val ilacAkisi = remember(ilacDao) {
        ilacDao.tumIlaclariGetir()
    }

    val ilaclar by ilacAkisi.collectAsState(
        initial = emptyList()
    )


    val fareAkisi = remember(fareDao) {
        fareDao.tumFareleriGetir()
    }

    val fareKayitlari by fareAkisi.collectAsState(
        initial = emptyList()
    )


    val protokolDao = remember(database) {
        database.protokolDao()
    }

    val protokolAkisi = remember(protokolDao) {
        protokolDao.tumProtokolleriGetir()
    }

    val protokoller by protokolAkisi.collectAsState(
        initial = emptyList()
    )


    val planDao = remember(database) {
        database.uygulamaPlaniDao()
    }

    val planAkisi = remember(planDao) {
        planDao.tumPlanlariGetir()
    }

    val planlar by planAkisi.collectAsState(
        initial = emptyList()
    )


    // Gerçek uygulama geçmişini veritabanından al
    val gecmisDao = remember(database) {
        database.uygulamaGecmisiDao()
    }

    val gecmisAkisi = remember(gecmisDao) {
        gecmisDao.tumGecmisiGetir()
    }

    val gecmisKayitlari by gecmisAkisi.collectAsState(
        initial = emptyList()
    )



    val fareler = fareKayitlari.map { kayit ->
        Fare(
            id = kayit.id,
            grup = kayit.grup,
            agirlik = kayit.agirlik
        )
    }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {

                val gorunurSayfalar = if (rol == KullaniciRolu.PERSONEL) {
                    listOf(
                        "Ana Sayfa",
                        "Takvim"
                    )
                } else {
                    listOf(
                        "Ana Sayfa",
                        "Fareler",
                        "İlaçlar",
                        "Takvim"
                    )
                }

                gorunurSayfalar.forEach { sayfa ->



                    NavigationBarItem(
                        selected = seciliSayfa == sayfa,
                        onClick = { seciliSayfa = sayfa },

                        icon = {
                            val simge = when (sayfa) {
                                "Ana Sayfa" -> Icons.Default.Home
                                "Fareler" -> Icons.Default.Favorite
                                "İlaçlar" -> Icons.Default.Add
                                else -> Icons.Default.Menu
                            }

                            Icon(
                                imageVector = simge,
                                contentDescription = sayfa
                            )
                        },

                        label = { Text(sayfa) },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = LabMouseColors.Blue,
                            selectedTextColor = LabMouseColors.Blue,
                            indicatorColor = androidx.compose.ui.graphics.Color(
                                0xFF243653
                            ),
                            unselectedIconColor = LabMouseColors.SubText,
                            unselectedTextColor = LabMouseColors.SubText
                        )
                    )

                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            LabMouseUstBaslik()

            when (seciliSayfa) {

                "Ana Sayfa" -> AnaSayfa(
                    fareSayisi = fareler.size,
                    planlar = planlar,
                    ilaclar = ilaclar
                )


                "Fareler" -> if (fareYonetebilir) FarelerSayfasi(
                    fareler = fareler,

                    fareEkle = { yeniFare ->
                        coroutineScope.launch(Dispatchers.IO) {
                            fareDao.fareEkle(
                                FareEntity(
                                    id = yeniFare.id,
                                    grup = yeniFare.grup,
                                    agirlik = yeniFare.agirlik
                                )
                            )
                        }
                    },

                    fareSil = { fare ->
                        coroutineScope.launch(Dispatchers.IO) {
                            fareDao.fareSil(
                                FareEntity(
                                    id = fare.id,
                                    grup = fare.grup,
                                    agirlik = fare.agirlik
                                )
                            )
                        }
                    },

                    fareGuncelle = { fare ->
                        coroutineScope.launch(Dispatchers.IO) {
                            fareDao.fareGuncelle(
                                FareEntity(
                                    id = fare.id,
                                    grup = fare.grup,
                                    agirlik = fare.agirlik
                                )
                            )
                        }
                    }
                )



                "İlaçlar" -> if (ilacYonetebilir) IlaclarSayfasi(
                    ilaclar = ilaclar,

                    ilacEkle = { ilac ->
                        coroutineScope.launch(Dispatchers.IO) {
                            ilacDao.ilacEkle(ilac)
                        }
                    },

                    ilacGuncelle = { ilac ->
                        coroutineScope.launch(Dispatchers.IO) {
                            ilacDao.ilacGuncelle(ilac)
                        }
                    },

                    ilacSil = { ilac ->
                        coroutineScope.launch(Dispatchers.IO) {
                            ilacDao.ilacSil(ilac)
                        }
                    }
                )




                "Takvim" -> {

                    var altSayfa by remember {
                        mutableStateOf("Planlar")
                    }


                    LaunchedEffect(rol, altSayfa) {
                        if (
                            !protokolYonetebilir &&
                            altSayfa == "Protokoller"
                        ) {
                            altSayfa = "Planlar"
                        }
                    }



                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { altSayfa = "Planlar" }
                        ) {
                            Text("Planlar")
                        }


                        if (protokolYonetebilir) {
                            OutlinedButton(
                                onClick = { altSayfa = "Protokoller" }
                            ) {
                                Text("Protokoller")
                            }
                        }


                        OutlinedButton(
                            onClick = { altSayfa = "Geçmiş" }
                        ) {
                            Text("Geçmiş")
                        }
                    }


                    if (altSayfa == "Planlar") {

                        UygulamaPlanlariSayfasi(
                            fareler = fareler,
                            ilaclar = ilaclar,
                            protokoller = protokoller,
                            planlar = planlar,


                            planOlusturabilir = planOlusturabilir,
                            planSonuclandirabilir = planSonuclandirabilir,




                            planEkle = { plan ->

                                if (planOlusturabilir) {

                                    coroutineScope.launch(Dispatchers.IO) {

                                        val yeniId = planDao.planEkle(plan)

                                        val kaydedilenPlan = plan.copy(
                                            id = yeniId.toInt()
                                        )

                                        HatirlaticiYoneticisi.hatirlaticiKur(
                                            context,
                                            kaydedilenPlan
                                        )
                                    }
                                }
                            },




                            planSil = { plan ->
                                coroutineScope.launch(Dispatchers.IO) {

                                    planDao.planSil(plan)

                                    HatirlaticiYoneticisi.hatirlaticiIptal(
                                        context,
                                        plan.id
                                    )
                                }
                            }

                        )


                    } else if (
                        altSayfa == "Protokoller" &&
                        protokolYonetebilir
                    ) {

                        ProtokollerSayfasi(
                            protokoller = protokoller,

                            protokolEkle = { protokol ->
                                coroutineScope.launch(Dispatchers.IO) {
                                    protokolDao.protokolEkle(protokol)
                                }
                            },

                            protokolGuncelle = { protokol ->
                                coroutineScope.launch(Dispatchers.IO) {
                                    protokolDao.protokolGuncelle(protokol)
                                }
                            },

                            protokolSil = { protokol ->
                                coroutineScope.launch(Dispatchers.IO) {
                                    protokolDao.protokolSil(protokol)
                                }
                            }
                        )

                    } else if (altSayfa == "Geçmiş") {


                        SonuclananPlanlarSayfasi(
                            planlar = planlar,
                            ilaclar = ilaclar,
                            protokoller = protokoller,
                            gecmisKayitlari = gecmisKayitlari
                        )

                    }

                }
            }
        }
    }
}



@Composable
fun AnaSayfa(
    fareSayisi: Int,
    planlar: List<UygulamaPlaniEntity>,
    ilaclar: List<IlacEntity>
) {
    val bugun = LocalDate.now().toString()
    val simdi = java.time.LocalDateTime.now()

    // Bugüne ait planların toplamı
    val bugunkuIslemSayisi = planlar.count {
        it.tarih == bugun
    }

    // Bugüne planlanan ve uygulanan işlemler
    val tamamlananSayisi = planlar.count {
        it.tarih == bugun &&
                it.durum == "Uygulandı"
    }

    // Tarihi geçmiş, hâlâ bekleyen uygulamalar
    val gecikenPlanlar = planlar.filter { plan ->
        plan.durum == "Bekliyor" &&
                runCatching {
                    val planZamani =
                        java.time.LocalDateTime.parse(
                            "${plan.tarih}T${plan.saat}"
                        )
                    planZamani.isBefore(simdi)
                }.getOrDefault(false)
    }.sortedWith(
        compareBy({ it.tarih }, { it.saat })
    )

    // Henüz zamanı gelmemiş uygulamalar

    val yaklasanPlanlar = planlar.filter { plan ->

        if (plan.durum != "Bekliyor") {
            false
        } else {
            runCatching {
                val planTarihi = LocalDate.parse(plan.tarih)
                val planSaati = java.time.LocalTime.parse(plan.saat)

                val planZamani = java.time.LocalDateTime.of(
                    planTarihi,
                    planSaati
                )

                !planZamani.isBefore(simdi)

            }.getOrDefault(false)
        }

    }.sortedWith(
        compareBy({ it.tarih }, { it.saat })
    )


    Column(



                modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BildirimTestButonu()
        // İlk satırdaki kartlar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            OzetKarti(
                baslik = "Toplam Fare",
                deger = fareSayisi.toString(),
                modifier = Modifier.weight(1f)
            )

            OzetKarti(
                baslik = "Bugünkü İşlem",
                deger = bugunkuIslemSayisi.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        // İkinci satırdaki kartlar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            OzetKarti(
                baslik = "Tamamlanan",
                deger = tamamlananSayisi.toString(),
                modifier = Modifier.weight(1f)
            )

            OzetKarti(
                baslik = "Geciken",
                deger = gecikenPlanlar.size.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        // Yaklaşan uygulamalar bölümü

        Text(
            text = "Yaklaşan Uygulamalar (${yaklasanPlanlar.size})",
            style = MaterialTheme.typography.titleLarge,
            color = LabMouseColors.Blue
        )


        if (yaklasanPlanlar.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Yaklaşan uygulama bulunmuyor.",
                    modifier = Modifier.padding(16.dp)
                )
            }

        } else {
            yaklasanPlanlar.forEach { plan ->
                LabMousePlanKarti(
                    plan = plan,
                    ilaclar = ilaclar,
                    gecikmis = false
                )
            }
        } // Geciken uygulamalar bölümü

        Text(
            text = "Geciken Uygulamalar",
            style = MaterialTheme.typography.titleLarge,
            color = LabMouseColors.Red
        )


        if (gecikenPlanlar.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Geciken uygulama bulunmuyor.",
                    modifier = Modifier.padding(16.dp)
                )
            }

        } else {
            gecikenPlanlar.forEach { plan ->
                LabMousePlanKarti(
                    plan = plan,
                    ilaclar = ilaclar,
                    gecikmis = true
                )
            }
        }

        }



            }







@Composable
fun FarelerSayfasi(
    fareler: List<Fare>,
    fareEkle: (Fare) -> Unit,
    fareSil: (Fare) -> Unit,
    fareGuncelle: (Fare) -> Unit
) {
    var formAcik by remember { mutableStateOf(false) }



    var duzenlenenId by remember { mutableStateOf<String?>(null) }

    var fareId by remember { mutableStateOf("") }
    var grup by remember { mutableStateOf("") }
    var agirlik by remember { mutableStateOf("") }

    val sayisalAgirlik =
        agirlik.replace(",", ".").toDoubleOrNull()

    val gecerli =
        fareId.isNotBlank() &&
                grup.isNotBlank() &&
                sayisalAgirlik != null &&
                sayisalAgirlik > 0 &&
                sayisalAgirlik.isFinite() &&
                (duzenlenenId != null ||
                        fareler.none { it.id == fareId.trim() })

    fun formuKapat() {
        formAcik = false
        duzenlenenId = null
        fareId = ""
        grup = ""
        agirlik = ""
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Fare Kayıtları (${fareler.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (formAcik) {

            Text(
                text = if (duzenlenenId == null)
                    "Yeni Fare Ekle"
                else
                    "Fare Bilgilerini Düzenle",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = fareId,
                onValueChange = { fareId = it },
                label = { Text("Fare ID") },
                enabled = duzenlenenId == null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = grup,
                onValueChange = { grup = it },
                label = { Text("Deney Grubu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = agirlik,
                onValueChange = { agirlik = it },
                label = { Text("Ağırlık (gram)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = gecerli,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val kayit = Fare(
                        id = fareId.trim(),
                        grup = grup.trim(),
                        agirlik = sayisalAgirlik!!
                    )

                    if (duzenlenenId == null) {
                        fareEkle(kayit)
                    } else {
                        fareGuncelle(kayit)
                    }

                    formuKapat()
                }
            ) {
                Text(
                    if (duzenlenenId == null)
                        "Fareyi Kaydet"
                    else
                        "Değişiklikleri Kaydet"
                )
            }

            TextButton(
                onClick = { formuKapat() }
            ) {
                Text("İptal")
            }

        } else {

            Button(
                onClick = {
                    duzenlenenId = null
                    fareId = ""
                    grup = ""
                    agirlik = ""
                    formAcik = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Yeni Fare Ekle")
            }
        }

        if (fareler.isEmpty()) {
            Text("Henüz kayıtlı fare bulunmuyor.")
        }


        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(fareler, key = { it.id }) { fare ->

                LabMouseFareKarti(
                    fare = fare,

                    onDuzenle = {
                        duzenlenenId = fare.id
                        fareId = fare.id
                        grup = fare.grup
                        agirlik = fare.agirlik.toString()
                        formAcik = true
                    },

                    onSil = {
                        fareSil(fare)

                        if (duzenlenenId == fare.id) {
                            formuKapat()
                        }
                    }
                )
            }
        }

    }
}



@Composable
fun OzetKarti(
    baslik: String,
    deger: String,
    modifier: Modifier = Modifier
) {
    val vurguRengi = when (baslik) {
        "Toplam Fare" -> LabMouseColors.Blue
        "Bugünkü İşlem" -> LabMouseColors.Purple
        "Tamamlanan" -> LabMouseColors.Green
        "Geciken" -> LabMouseColors.Red
        else -> LabMouseColors.Blue
    }

    Card(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            18.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = LabMouseColors.Card
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(
                        color = vurguRengi,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )

            Text(
                text = deger,
                style = MaterialTheme.typography.headlineLarge,
                color = vurguRengi
            )

            Text(
                text = baslik,
                style = MaterialTheme.typography.bodySmall,
                color = LabMouseColors.SubText
            )
        }
    }
}


@Composable
fun BasitSayfa(
    baslik: String,
    aciklama: String
) {
    Text(
        baslik,
        style = MaterialTheme.typography.titleLarge
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            aciklama,
            modifier = Modifier.padding(20.dp)
        )
    }
}



@Composable
fun IlaclarSayfasi(
    ilaclar: List<IlacEntity>,
    ilacEkle: (IlacEntity) -> Unit,
    ilacGuncelle: (IlacEntity) -> Unit,
    ilacSil: (IlacEntity) -> Unit
) {
    var formAcik by remember { mutableStateOf(false) }
    var duzenlenenId by remember { mutableStateOf<Int?>(null) }

    var ilacAdi by remember { mutableStateOf("") }
    var aciklama by remember { mutableStateOf("") }
    var birim by remember { mutableStateOf("") }

    var silinecekIlac by remember {
        mutableStateOf<IlacEntity?>(null)
    }

    fun formuTemizle() {
        formAcik = false
        duzenlenenId = null
        ilacAdi = ""
        aciklama = ""
        birim = ""
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "İlaç Kayıtları (${ilaclar.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (formAcik) {

            Text(
                text = if (duzenlenenId == null)
                    "Yeni İlaç Ekle"
                else
                    "İlaç Bilgilerini Düzenle",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = ilacAdi,
                onValueChange = { ilacAdi = it },
                label = { Text("İlaç Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = aciklama,
                onValueChange = { aciklama = it },
                label = { Text("Açıklama") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = birim,
                onValueChange = { birim = it },
                label = { Text("Birim (mg, mL vb.)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = ilacAdi.isNotBlank()
                        && birim.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {

                    val kayit = IlacEntity(
                        id = duzenlenenId ?: 0,
                        ad = ilacAdi.trim(),
                        aciklama = aciklama.trim(),
                        birim = birim.trim()
                    )

                    if (duzenlenenId == null) {
                        ilacEkle(kayit)
                    } else {
                        ilacGuncelle(kayit)
                    }

                    formuTemizle()
                }
            ) {
                Text("Kaydet")
            }

            TextButton(onClick = { formuTemizle() }) {
                Text("İptal")
            }

        } else {

            Button(
                onClick = {
                    formuTemizle()
                    formAcik = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Yeni İlaç Ekle")
            }
        }

        if (ilaclar.isEmpty()) {
            Text("Henüz kayıtlı ilaç bulunmuyor.")
        }

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            items(
                count = ilaclar.size,
                key = { index -> ilaclar[index].id }
            ) { index ->

                val ilac = ilaclar[index]

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = ilac.ad,
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text("Birim: ${ilac.birim}")

                        if (ilac.aciklama.isNotBlank()) {
                            Text(ilac.aciklama)
                        }

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    duzenlenenId = ilac.id
                                    ilacAdi = ilac.ad
                                    aciklama = ilac.aciklama
                                    birim = ilac.birim
                                    formAcik = true
                                }
                            ) {
                                Text("Düzenle")
                            }

                            TextButton(
                                onClick = {
                                    silinecekIlac = ilac
                                }
                            ) {
                                Text("Sil")
                            }
                        }
                    }
                }
            }
        }
    }

    silinecekIlac?.let { ilac ->
        AlertDialog(
            onDismissRequest = {
                silinecekIlac = null
            },
            title = { Text("İlaç kaydını sil") },
            text = {
                Text(
                    "${ilac.ad} kaydını silmek istiyor musun?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ilacSil(ilac)
                        silinecekIlac = null
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        silinecekIlac = null
                    }
                ) {
                    Text("İptal")
                }
            }
        )
    }
}



@Composable
fun ProtokollerSayfasi(
    protokoller: List<ProtokolEntity>,
    protokolEkle: (ProtokolEntity) -> Unit,
    protokolGuncelle: (ProtokolEntity) -> Unit,
    protokolSil: (ProtokolEntity) -> Unit
) {
    var formAcik by remember { mutableStateOf(false) }
    var duzenlenenId by remember {
        mutableStateOf<Int?>(null)
    }

    var kod by remember { mutableStateOf("") }
    var ad by remember { mutableStateOf("") }
    var aciklama by remember { mutableStateOf("") }
    var tarih by remember { mutableStateOf("") }

    var silinecek by remember {
        mutableStateOf<ProtokolEntity?>(null)
    }

    fun formuTemizle() {
        kod = ""
        ad = ""
        aciklama = ""
        tarih = ""
        duzenlenenId = null
        formAcik = false
    }

    val tarihGecerli = try {
        LocalDate.parse(tarih)
        true
    } catch (e: Exception) {
        false
    }

    val kodTekrari = protokoller.any {
        it.protokolKodu.equals(kod.trim(), ignoreCase = true) &&
                it.id != duzenlenenId
    }

    val formGecerli =
        kod.isNotBlank() &&
                ad.isNotBlank() &&
                tarihGecerli &&
                !kodTekrari

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                text = "Deney Protokolleri",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Text("Toplam protokol: ${protokoller.size}")
        }

        if (formAcik) {

            item {
                Text(
                    text = if (duzenlenenId == null)
                        "Yeni Protokol"
                    else
                        "Protokol Düzenle",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                OutlinedTextField(
                    value = kod,
                    onValueChange = { kod = it },
                    label = { Text("Protokol Kodu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = ad,
                    onValueChange = { ad = it },
                    label = { Text("Protokol Adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = tarih,
                    onValueChange = { tarih = it },
                    label = {
                        Text("Başlangıç Tarihi (YYYY-MM-DD)")
                    },
                    singleLine = true,
                    isError = tarih.isNotEmpty() && !tarihGecerli,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = aciklama,
                    onValueChange = { aciklama = it },
                    label = { Text("Açıklama") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (kodTekrari) {
                item {
                    Text(
                        text = "Bu protokol kodu zaten kullanılıyor.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Button(
                    enabled = formGecerli,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val kayit = ProtokolEntity(
                            id = duzenlenenId ?: 0,
                            protokolKodu = kod.trim(),
                            protokolAdi = ad.trim(),
                            aciklama = aciklama.trim(),
                            baslangicTarihi = tarih
                        )

                        if (duzenlenenId == null) {
                            protokolEkle(kayit)
                        } else {
                            protokolGuncelle(kayit)
                        }

                        formuTemizle()
                    }
                ) {
                    Text("Protokolü Kaydet")
                }
            }

            item {
                TextButton(
                    onClick = { formuTemizle() }
                ) {
                    Text("İptal")
                }
            }

        } else {
            item {
                Button(
                    onClick = { formAcik = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Yeni Protokol Ekle")
                }
            }
        }

        if (protokoller.isEmpty()) {
            item {
                Text("Henüz kayıtlı protokol yok.")
            }
        }

        items(
            count = protokoller.size,
            key = { index -> protokoller[index].id }
        ) { index ->

            val protokol = protokoller[index]

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = protokol.protokolKodu,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(protokol.protokolAdi)

                    Text(
                        "Başlangıç: ${protokol.baslangicTarihi}"
                    )

                    if (protokol.aciklama.isNotBlank()) {
                        Text(protokol.aciklama)
                    }

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                duzenlenenId = protokol.id
                                kod = protokol.protokolKodu
                                ad = protokol.protokolAdi
                                aciklama = protokol.aciklama
                                tarih = protokol.baslangicTarihi
                                formAcik = true
                            }
                        ) {
                            Text("Düzenle")
                        }

                        TextButton(
                            onClick = {
                                silinecek = protokol
                            }
                        ) {
                            Text("Sil")
                        }
                    }
                }
            }
        }
    }

    silinecek?.let { protokol ->
        AlertDialog(
            onDismissRequest = {
                silinecek = null
            },
            title = { Text("Protokolü Sil") },
            text = {
                Text(
                    "${protokol.protokolKodu} silinsin mi?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        protokolSil(protokol)
                        silinecek = null
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { silinecek = null }
                ) {
                    Text("İptal")
                }
            }
        )
    }
}



@Composable
fun SecimMenusu(
    baslik: String,
    seciliYazi: String,
    secenekler: List<Pair<String, String>>,
    secildi: (String) -> Unit
) {
    var acik by remember {
        mutableStateOf(false)
    }

    Box {
        OutlinedButton(
            onClick = { acik = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$baslik: $seciliYazi")
        }

        DropdownMenu(
            expanded = acik,
            onDismissRequest = { acik = false }
        ) {
            secenekler.forEach { secenek ->
                DropdownMenuItem(
                    text = { Text(secenek.second) },
                    onClick = {
                        secildi(secenek.first)
                        acik = false
                    }
                )
            }
        }
    }
}


@Composable

fun UygulamaPlanlariSayfasi(
    fareler: List<Fare>,
    ilaclar: List<IlacEntity>,
    protokoller: List<ProtokolEntity>,
    planlar: List<UygulamaPlaniEntity>,
    planEkle: (UygulamaPlaniEntity) -> Unit,
    planSil: (UygulamaPlaniEntity) -> Unit,
    planOlusturabilir: Boolean,
    planSonuclandirabilir: Boolean
) {


    val context = LocalContext.current

    val gecmisDao = remember(context) {
        LabMouseDatabase.getDatabase(context)
            .uygulamaGecmisiDao()
    }

    val kapsam = rememberCoroutineScope()

    var durumOnayPlani by remember {
        mutableStateOf<UygulamaPlaniEntity?>(null)
    }

    var secilenYeniDurum by remember {
        mutableStateOf("")
    }



    var formAcik by remember {
        mutableStateOf(false)
    }


    LaunchedEffect(planOlusturabilir) {
        if (!planOlusturabilir) {
            formAcik = false
        }
    }


    var seciliFare by remember {
        mutableStateOf("")
    }

    var seciliIlac by remember {
        mutableStateOf<Int?>(null)
    }

    var seciliProtokol by remember {
        mutableStateOf<Int?>(null)
    }

    var tarih by remember { mutableStateOf("") }
    var saat by remember { mutableStateOf("") }
    var doz by remember { mutableStateOf("") }

    var silinecekPlan by remember {
        mutableStateOf<UygulamaPlaniEntity?>(null)
    }

    var durumKaydediliyor by remember {
        mutableStateOf(false)
    }

    val secilenIlac = ilaclar.find {
        it.id == seciliIlac
    }

    val dozSayisi = doz.replace(",", ".").toDoubleOrNull()

    val tarihGecerli = try {
        LocalDate.parse(tarih)
        true
    } catch (e: Exception) {
        false
    }

    val saatGecerli = try {
        LocalTime.parse(saat)
        saat.matches(Regex("""\d{2}:\d{2}"""))
    } catch (e: Exception) {
        false
    }

    val formGecerli =
        fareler.any { it.id == seciliFare } &&
                secilenIlac != null &&
                protokoller.any { it.id == seciliProtokol } &&
                tarihGecerli &&
                saatGecerli &&
                dozSayisi != null &&
                dozSayisi.isFinite() &&
                dozSayisi > 0

    fun formuTemizle() {
        formAcik = false
        seciliFare = ""
        seciliIlac = null
        seciliProtokol = null
        tarih = ""
        saat = ""
        doz = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Uygulama Planları",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Toplam plan: ${planlar.size}")

        if (formAcik) {

            Text(
                text = "Yeni Uygulama Planı",
                style = MaterialTheme.typography.titleMedium
            )

            SecimMenusu(
                baslik = "Fare",
                seciliYazi = seciliFare.ifBlank {
                    "Seçiniz"
                },
                secenekler = fareler.map {
                    it.id to it.id
                },
                secildi = { seciliFare = it }
            )

            SecimMenusu(
                baslik = "İlaç",
                seciliYazi = secilenIlac?.ad ?: "Seçiniz",
                secenekler = ilaclar.map {
                    it.id.toString() to it.ad
                },
                secildi = {
                    seciliIlac = it.toIntOrNull()
                }
            )

            SecimMenusu(
                baslik = "Protokol",
                seciliYazi = protokoller.find {
                    it.id == seciliProtokol
                }?.protokolKodu ?: "Seçiniz",
                secenekler = protokoller.map {
                    it.id.toString() to
                            "${it.protokolKodu} - ${it.protokolAdi}"
                },
                secildi = {
                    seciliProtokol = it.toIntOrNull()
                }
            )

            OutlinedTextField(
                value = tarih,
                onValueChange = { tarih = it },
                label = {
                    Text("Tarih (YYYY-MM-DD)")
                },
                isError = tarih.isNotEmpty() && !tarihGecerli,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = saat,
                onValueChange = { saat = it },
                label = {
                    Text("Saat (HH:mm)")
                },
                isError = saat.isNotEmpty() && !saatGecerli,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = doz,
                onValueChange = { doz = it },
                label = {
                    Text("Protokoldeki Doz")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Doz birimi: " +
                        (secilenIlac?.birim ?: "İlaç seçiniz")
            )

            Button(
                enabled = formGecerli,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val yeniPlan = UygulamaPlaniEntity(
                        fareId = seciliFare,
                        ilacId = seciliIlac!!,
                        protokolId = seciliProtokol!!,
                        tarih = tarih,
                        saat = saat,
                        doz = dozSayisi!!,
                        dozBirimi = secilenIlac!!.birim,
                        durum = "Bekliyor"
                    )

                    planEkle(yeniPlan)
                    formuTemizle()
                }
            ) {
                Text("Planı Kaydet")
            }

            TextButton(
                onClick = { formuTemizle() }
            ) {
                Text("İptal")
            }

        } else {


            if (planOlusturabilir) {
                Button(
                    onClick = {
                        formuTemizle()
                        formAcik = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Yeni Plan Oluştur")
                }
            }

        }

        if (planlar.isEmpty()) {
            Text("Henüz uygulama planı bulunmuyor.")
        }

        planlar.forEach { plan ->

            val fare = fareler.find {
                it.id == plan.fareId
            }

            val ilac = ilaclar.find {
                it.id == plan.ilacId
            }

            val protokol = protokoller.find {
                it.id == plan.protokolId
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${plan.tarih}  ${plan.saat}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Fare: ${fare?.id ?: plan.fareId}")
                    Text("İlaç: ${ilac?.ad ?: "Bilinmiyor"}")
                    Text(
                        "Protokol: " +
                                (protokol?.protokolKodu ?: "Bilinmiyor")
                    )

                    Text(
                        "Planlanan doz: " +
                                "${plan.doz} ${plan.dozBirimi}"
                    )

                    Text("Durum: ${plan.durum}")


                    if (plan.durum == "Bekliyor") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            if (planSonuclandirabilir) {

                                Button(
                                    onClick = {
                                        durumOnayPlani = plan
                                        secilenYeniDurum = "Uygulandı"
                                    }
                                ) {
                                    Text("Uygulandı")
                                }

                                OutlinedButton(
                                    onClick = {
                                        durumOnayPlani = plan
                                        secilenYeniDurum = "Atlandı"
                                    }
                                ) {
                                    Text("Atlandı")
                                }
                            }

                        }
                    }



                    if (planOlusturabilir) {

                        TextButton(
                            onClick = {
                                silinecekPlan = plan
                            }
                        ) {
                            Text("Planı Sil")
                        }
                    }

                }
            }
        }
    }




    durumOnayPlani?.let { plan ->

        AlertDialog(
            onDismissRequest = {
                if (!durumKaydediliyor) {
                    durumOnayPlani = null
                }
            },

            title = {
                Text("Uygulama Durumunu Onayla")
            },

            text = {
                Text(
                    "Bu plan '${secilenYeniDurum}' olarak " +
                            "işaretlenecek ve işlem geçmişine " +
                            "kaydedilecek. Onaylıyor musunuz?"
                )
            },

            confirmButton = {
                TextButton(
                    enabled = planSonuclandirabilir && !durumKaydediliyor,
                    onClick = {
                        if (planSonuclandirabilir && !durumKaydediliyor) {
                            val yeniDurum = secilenYeniDurum
                            durumKaydediliyor = true

                            kapsam.launch {
                                try {
                                    val simdi =
                                        java.time.OffsetDateTime.now().toString()

                                    kotlinx.coroutines.withContext(Dispatchers.IO) {
                                        gecmisDao.uygulamaSonucunuKaydet(
                                            planId = plan.id,
                                            yeniDurum = yeniDurum,
                                            gerceklesmeZamani =
                                                if (yeniDurum == "Uygulandı") {
                                                    simdi
                                                } else {
                                                    null
                                                },
                                            kayitZamani = simdi,
                                            aciklama = ""
                                        )
                                    }

                                    HatirlaticiYoneticisi.hatirlaticiIptal(
                                        context,
                                        plan.id
                                    )

                                    durumOnayPlani = null

                                    android.widget.Toast.makeText(
                                        context,
                                        "İşlem geçmişe kaydedildi.",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()

                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Kayıt hatası: ${e.message}",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()

                                } finally {
                                    durumKaydediliyor = false
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        if (durumKaydediliyor) {
                            "Kaydediliyor..."
                        } else {
                            "Onayla"
                        }
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !durumKaydediliyor,
                    onClick = {
                        durumOnayPlani = null
                    }
                ) {
                    Text("İptal")
                }
            }
        )
    }


    silinecekPlan?.let { plan ->

        AlertDialog(
            onDismissRequest = {
                silinecekPlan = null
            },
            title = {
                Text("Uygulama Planını Sil")
            },
            text = {
                Text(
                    "${plan.tarih} tarihli plan silinsin mi?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        planSil(plan)
                        silinecekPlan = null
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        silinecekPlan = null
                    }
                ) {
                    Text("İptal")
                }
            }
        )
    }
}



@Composable
fun SonuclananPlanlarSayfasi(
    planlar: List<UygulamaPlaniEntity>,
    ilaclar: List<IlacEntity>,
    protokoller: List<ProtokolEntity>,
    gecmisKayitlari: List<UygulamaGecmisiEntity>
) {
    val uygulananSayisi = gecmisKayitlari.count {
        it.durum == "Uygulandı"
    }

    val atlananSayisi = gecmisKayitlari.count {
        it.durum == "Atlandı"
    }

    fun zamaniBicimlendir(deger: String?): String {
        if (deger.isNullOrBlank()) {
            return "Kaydedilmedi"
        }

        return runCatching {
            java.time.OffsetDateTime.parse(deger)
                .format(
                    java.time.format.DateTimeFormatter
                        .ofPattern("dd.MM.yyyy HH:mm")
                )
        }.getOrDefault(deger)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                text = "Uygulama Geçmişi",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                OzetKarti(
                    baslik = "Uygulandı",
                    deger = uygulananSayisi.toString(),
                    modifier = Modifier.weight(1f)
                )

                OzetKarti(
                    baslik = "Atlandı",
                    deger = atlananSayisi.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (gecmisKayitlari.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Henüz işlem geçmişi bulunmuyor.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(
            gecmisKayitlari,
            key = { it.id }
        ) { kayit ->

            val plan = planlar.find {
                it.id == kayit.planId
            }

            val ilac = ilaclar.find {
                it.id == plan?.ilacId
            }

            val protokol = protokoller.find {
                it.id == plan?.protokolId
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Fare: ${plan?.fareId ?: "Bilinmiyor"}",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "İlaç: ${ilac?.ad ?: "Bilinmiyor"}"
                    )

                    Text(
                        text = "Protokol: " +
                                (protokol?.protokolKodu ?: "Bilinmiyor")
                    )

                    Text(
                        text = "Planlanan: " +
                                "${plan?.tarih ?: "-"} " +
                                "${plan?.saat ?: "-"}"
                    )

                    Text(
                        text = "Durum: ${kayit.durum}",
                        color =
                            if (kayit.durum == "Uygulandı") {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                    )

                    if (kayit.durum == "Uygulandı") {
                        Text(
                            text = "Gerçekleşme zamanı: " +
                                    zamaniBicimlendir(
                                        kayit.gerceklesmeZamani
                                    )
                        )
                    }

                    Text(
                        text = "Kayıt zamanı: " +
                                zamaniBicimlendir(
                                    kayit.kayitZamani
                                )
                    )

                    if (kayit.aciklama.isNotBlank()) {
                        Text(
                            text = "Açıklama: ${kayit.aciklama}"
                        )
                    }
                }
            }
        }
    }
}


fun labMouseTestBildirimiGonder(context: Context) {

    val kanalId = "labmouse_hatirlatmalar"

    val bildirimYoneticisi =
        context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

    // Android 8 ve üzeri için bildirim kanalı
    val kanal = NotificationChannel(
        kanalId,
        "LabMouse Hatırlatmaları",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "İlaç uygulama hatırlatmaları"
    }

    bildirimYoneticisi.createNotificationChannel(kanal)

    // Bildirim izni kontrolü
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        context.checkSelfPermission(
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val bildirim = Notification.Builder(context, kanalId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("LabMouse Test Bildirimi")
        .setContentText(
            "Bildirim sistemi başarıyla çalışıyor!"
        )
        .setAutoCancel(true)
        .build()

    bildirimYoneticisi.notify(1001, bildirim)
}


@Composable
fun BildirimTestButonu() {

    val context = LocalContext.current

    val izinIsteyici = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { izinVerildi ->

        if (izinVerildi) {
            labMouseTestBildirimiGonder(context)
        } else {
            android.widget.Toast.makeText(
                context,
                "Bildirim izni verilmedi.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    Button(
        onClick = {
            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                izinIsteyici.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            } else {
                labMouseTestBildirimiGonder(context)
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Test Bildirimi Gönder")
    }
}
