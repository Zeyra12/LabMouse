
package com.example.labmouse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LabMouseFareKarti(
    fare: Fare,
    onDuzenle: () -> Unit,
    onSil: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = LabMouseColors.Card
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = LabMouseColors.Blue
                    )

                    Text(
                        text = fare.id,
                        style = MaterialTheme.typography.titleMedium,
                        color = LabMouseColors.Text
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF163F5B)
                ) {
                    Text(
                        text = fare.grup,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        color = LabMouseColors.Blue,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            HorizontalDivider(
                color = Color(0xFF304563)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ağırlık",
                    color = LabMouseColors.SubText
                )

                Text(
                    text = "${fare.agirlik} g",
                    color = LabMouseColors.Text
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDuzenle,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Düzenle")
                }

                OutlinedButton(
                    onClick = onSil,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LabMouseColors.Red
                    )
                ) {
                    Text("Sil")
                }
            }
        }
    }
}


