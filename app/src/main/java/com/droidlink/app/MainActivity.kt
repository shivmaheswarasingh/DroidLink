
package com.droidlink.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Navy = Color(0xFF101A2C)
private val Panel = Color(0xFF1B2940)
private val Cyan = Color(0xFF36C5D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DroidLinkHome() }
    }
}

@Composable
fun DroidLinkHome() {
    var showPairDialog by remember { mutableStateOf(false) }
    var pairingCode by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            background = Navy,
            surface = Panel
        )
    ) {
        Scaffold(containerColor = Navy) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "DROIDLINK",
                        color = Cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Device Control",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Kelola perangkat Android yang telah Anda hubungkan",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Devices,
                                    null,
                                    tint = Cyan
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Perangkat saya",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            DeviceRow(
                                "Samsung Note 20",
                                "Perangkat ini",
                                true
                            )

                            HorizontalDivider(
                                color = Color(0xFF35445C),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )

                            DeviceRow(
                                "Samsung S26",
                                "Belum terhubung",
                                false
                            )

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    pairingCode = Random.nextInt(
                                        100000,
                                        1000000
                                    ).toString()
                                    showPairDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan,
                                    contentColor = Navy
                                )
                            ) {
                                Text("Hubungkan Perangkat")
                            }
                        }
                    }
                }

                item {
                    Text(
                        "FITUR",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    FeatureCard(
                        "Keamanan perangkat",
                        "Pengaturan keamanan dan izin perangkat",
                        Icons.Default.Security
                    )

                    FeatureCard(
                        "Pengaturan",
                        "Tema, akun, dan preferensi aplikasi",
                        Icons.Default.Settings
                    )
                }

                item {
                    Text(
                        "Versi prototipe 0.2.0",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }

        if (showPairDialog) {
            AlertDialog(
                onDismissRequest = {
                    showPairDialog = false
                },
                containerColor = Panel,
                title = {
                    Text(
                        "Kode Pairing DroidLink",
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            pairingCode,
                            color = Cyan,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Kode ini dibuat secara lokal " +
                                "untuk tahap prototipe. " +
                                "Koneksi antar-HP belum aktif.",
                            color = Color.LightGray
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showPairDialog = false
                        }
                    ) {
                        Text("Tutup", color = Cyan)
                    }
                }
            )
        }
    }
}

@Composable
fun DeviceRow(name: String, status: String, online: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(
                    Color(0xFF263A55),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Devices,
                null,
                tint = Cyan
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                name,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                status,
                color = Color.LightGray,
                fontSize = 12.sp
            )
        }

        Text(
            if (online) "LOKAL" else "OFFLINE",
            color = if (online) Cyan else Color.Gray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = Cyan,
                modifier = Modifier.size(26.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    title,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    subtitle,
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }
    }
}
