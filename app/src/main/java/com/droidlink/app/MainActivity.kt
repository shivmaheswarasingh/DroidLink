package com.droidlink.app

import android.os.Bundle
import android.widget.Toast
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlin.random.Random

private val Navy = Color(0xFF101A2C)
private val Panel = Color(0xFF1B2940)
private val Cyan = Color(0xFF36C5D8)

private val database by lazy {
    FirebaseDatabase.getInstance(
        "https://droidlink-f375c-default-rtdb.asia-southeast1.firebasedatabase.app"
    ).reference
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseAuth.getInstance()
            .signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Login Firebase berhasil",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        "Login gagal: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

        setContent {
            DroidLinkHome()
        }
    }
}

@Composable
fun DroidLinkHome() {

    val context = androidx.compose.ui.platform.LocalContext.current

    var pairingCode by remember { mutableStateOf("") }
    var enteredCode by remember { mutableStateOf("") }

    var showGeneratedDialog by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            background = Navy,
            surface = Panel
        )
    ) {

        Scaffold(
            containerColor = Navy
        ) { padding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // HEADER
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
                        "Hubungkan perangkat Android",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }

                // PERANGKAT SAYA
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Column(
                            Modifier.padding(18.dp)
                        ) {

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
                                "Perangkat Android kedua",
                                "Belum terhubung",
                                false
                            )

                            Spacer(Modifier.height(16.dp))

                            // BUAT KODE PAIRING
                            Button(
                                onClick = {

                                    val uid = FirebaseAuth
                                        .getInstance()
                                        .currentUser?.uid

                                    if (uid == null) {

                                        Toast.makeText(
                                            context,
                                            "Firebase belum login. Tunggu sebentar lalu coba lagi.",
                                            Toast.LENGTH_LONG
                                        ).show()

                                    } else {

                                        val newCode =
                                            Random.nextInt(
                                                100000,
                                                1000000
                                            ).toString()

                                        pairingCode = newCode

                                        database.child("devices")
                                            .child(uid)
                                            .child("pairingCode")
                                            .setValue(newCode)
                                            .addOnSuccessListener {

                                                Toast.makeText(
                                                    context,
                                                    "Kode berhasil disimpan",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                showGeneratedDialog = true
                                            }
                                            .addOnFailureListener { error ->

                                                Toast.makeText(
                                                    context,
                                                    "Gagal: ${error.message}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan,
                                    contentColor = Navy
                                )
                            ) {
                                Text("Buat Kode Pairing")
                            }
                        }
                    }
                }

                // MASUKKAN KODE
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Column(
                            Modifier.padding(18.dp)
                        ) {

                            Text(
                                "Masukkan Kode Pairing",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = enteredCode,
                                onValueChange = {
                                    enteredCode = it
                                        .filter { char ->
                                            char.isDigit()
                                        }
                                        .take(6)
                                },
                                label = {
                                    Text("Kode 6 digit")
                                },
                                placeholder = {
                                    Text("Contoh: 123456")
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Cyan,
                                    unfocusedBorderColor = Color.Gray,
                                    focusedLabelColor = Cyan,
                                    unfocusedLabelColor = Color.LightGray
                                )
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    showResultDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan,
                                    contentColor = Navy
                                )
                            ) {
                                Text("Hubungkan")
                            }
                        }
                    }
                }

                // KEAMANAN DAN PENGATURAN
                item {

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

                // VERSI
                item {
                    Text(
                        "Versi prototipe 0.3.1",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // DIALOG KODE
        if (showGeneratedDialog) {

            AlertDialog(
                onDismissRequest = {
                    showGeneratedDialog = false
                },
                containerColor = Panel,
                title = {
                    Text(
                        "Kode Pairing",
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
                            "Kode berhasil disimpan di Firebase. " +
                                "Pairing antar-HP belum aktif.",
                            color = Color.LightGray
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showGeneratedDialog = false
                        }
                    ) {
                        Text(
                            "Tutup",
                            color = Cyan
                        )
                    }
                }
            )
        }

        // DIALOG HUBUNGKAN
        if (showResultDialog) {

            AlertDialog(
                onDismissRequest = {
                    showResultDialog = false
                },
                containerColor = Panel,
                title = {
                    Text(
                        "Pairing belum aktif",
                        color = Color.White
                    )
                },
                text = {
                    Text(
                        "Kode $enteredCode sudah dimasukkan. " +
                            "DroidLink masih memerlukan sistem pairing " +
                            "antar-perangkat agar HP benar-benar terhubung.",
                        color = Color.LightGray
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResultDialog = false
                        }
                    ) {
                        Text(
                            "Mengerti",
                            color = Cyan
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun DeviceRow(
    name: String,
    status: String,
    online: Boolean
) {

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

        Column(
            Modifier.weight(1f)
        ) {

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
