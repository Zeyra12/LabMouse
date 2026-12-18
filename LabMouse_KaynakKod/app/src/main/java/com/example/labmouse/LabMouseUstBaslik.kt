
package com.example.labmouse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LabMouseUstBaslik() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF14243D)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Color(0xFF203D57),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = "Laboratuvar",
                    tint = LabMouseColors.Blue,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "LABORATUVAR YÖNETİMİ",
                    style = MaterialTheme.typography.labelSmall,
                    color = LabMouseColors.SubText
                )

                Text(
                    text = "LabMouse",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LabMouseColors.Text
                )

                Text(
                    text = "Deney ve uygulama takip sistemi",
                    style = MaterialTheme.typography.bodySmall,
                    color = LabMouseColors.SubText
                )
            }
        }
    }
}
