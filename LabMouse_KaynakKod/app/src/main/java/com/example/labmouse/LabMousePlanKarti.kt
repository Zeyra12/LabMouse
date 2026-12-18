
package com.example.labmouse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.labmouse.data.IlacEntity
import com.example.labmouse.data.UygulamaPlaniEntity

@Composable
fun LabMousePlanKarti(
    plan: UygulamaPlaniEntity,
    ilaclar: List<IlacEntity>,
    gecikmis: Boolean
) {
    val durumRengi =
        if (gecikmis) LabMouseColors.Red
        else LabMouseColors.Blue

    val durumArkaPlani =
        if (gecikmis) Color(0xFF552638)
        else Color(0xFF163F5B)

    val ilacAdi = ilaclar.find {
        it.id == plan.ilacId
    }?.ad ?: "İlaç bulunamadı"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = LabMouseColors.Card
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fare ${plan.fareId}",
                    style = MaterialTheme.typography.titleMedium,
                    color = LabMouseColors.Text
                )

                Box(
                    modifier = Modifier
                        .background(
                            durumArkaPlani,
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = if (gecikmis)
                            "Gecikti"
                        else
                            "Bekliyor",
                        color = durumRengi,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            HorizontalDivider(
                color = Color(0xFF304563)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = LabMouseColors.Purple
                )

                Text(
                    text = ilacAdi,
                    color = LabMouseColors.SubText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = LabMouseColors.Blue
                )

                Text(
                    text = "${plan.tarih} · ${plan.saat}",
                    color = LabMouseColors.SubText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Doz: ${plan.doz} ${plan.dozBirimi}",
                style = MaterialTheme.typography.bodySmall,
                color = LabMouseColors.SubText
            )
        }
    }
}

