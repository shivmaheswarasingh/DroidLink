
package com.droidlink.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

private const val WORKER_URL =
    "https://droidlink-pairing.elangaryautama.workers.dev"

private val Navy = Color(0xFF101A2C)
private val Panel = Color(0xFF1B2940)
private val Cyan = Color(0xFF36C5D8)

data class PairedDevice(
    val id: String,
    val uid: String,
    val name: String,
    val status: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseAuth.getInstance()
            .signInAnonymously()
            .addOnCompleteListener(this) { task ->
                val message = if (task.isSuccessful) {
                    "Login Firebase berhasil"
                } else {
                    "Login gagal: ${task.exception?.message}"
                }

                Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }

        setContent {
            DroidLinkHome()
        }
    }
}

fun firebaseRequest(
    method: String,
    path: String,
    body: JSONObject? = null,
    callback: (Boolean, JSONObject) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser

    if (user == null) {
        callback(
            false,
            JSONObject().put("message", "Firebase belum login")
        )
        return
    }

    user.getIdToken(false)
        .addOnCompleteListener { tokenTask ->

            if (!tokenTask.isSuccessful) {
                callback(
                    false,
                    JSONObject().put(
                        "message",
                        tokenTask.exception?.message ?: "Gagal mengambil token"
                    )
                )
                return@addOnCompleteListener
            }

            val token = tokenTask.result?.token

            if (token.isNullOrBlank()) {
                callback(
                    false,
                    JSONObject().put("message", "Token Firebase kosong")
                )
                return@addOnCompleteListener
            }

            thread {
                var connection: HttpURLConnection? = null

                try {
                    connection = URL("$WORKER_URL$path")
                        .openConnection() as HttpURLConnection

                    connection.requestMethod = method
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000

                    connection.setRequestProperty(
                        "Authorization",
                        "Bearer $token"
                    )

                    connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                    )

                    if (body != null) {
                        connection.doOutput = true

                        connection.outputStream.use { output ->
                            output.write(body.toString().toByteArray())
                        }
                    }

                    val responseCode = connection.responseCode

                    val stream = if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                    val responseText = stream?.bufferedReader()?.use {
                        it.readText()
                    } ?: "{}"

                    val response = JSONObject(responseText)

                    val success =
                        responseCode in 200..299 &&
                            response.optBoolean("success", false)

                    callback(success, response)

                } catch (error: Exception) {

                    callback(
                        false,
                        JSONObject().put(
                            "message",
                            error.message ?: "Koneksi gagal"
                        )
                    )

                } finally {
                    connection?.disconnect()
                }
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

    var resultMessage by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    var devices by remember {
        mutableStateOf<List<PairedDevice>>(emptyList())
    }

    fun showToast(message: String) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    fun createPairingCode() {

        loading = true

        firebaseRequest(
            method = "POST",
            path = "/pair/create",
            body = JSONObject()
        ) { success, response ->

            loading = false

            if (success) {
                pairingCode = response.optString("pairingCode")

                showGeneratedDialog = true
            } else {
                resultMessage = response.optString(
                    "message",
                    "Gagal membuat kode"
                )

                showResultDialog = true
            }
        }
    }

    fun connectDevice() {

        if (enteredCode.length != 6) {
            showToast("Masukkan kode 6 digit")
            return
        }

        loading = true

        val body = JSONObject()
            .put("pairingCode", enteredCode)
            .put("deviceName", android.os.Build.MODEL)

        firebaseRequest(
            method = "POST",
            path = "/pair/redeem",
            body = body
        ) { success, response ->

            loading = false

            resultMessage = response.optString(
                "message",
                if (success) "Perangkat berhasil terhubung"
                else "Pairing gagal"
            )

            showResultDialog = true

            if (success) {
                enteredCode = ""
            }
        }
    }

    fun loadDevices() {

        loading = true

        firebaseRequest(
            method = "GET",
            path = "/devices"
        ) { success, response ->

            loading = false

            if (success) {

                val array = response.optJSONArray("devices")
                val newDevices = mutableListOf<PairedDevice>()

                if (array != null) {

                    for (i in 0 until array.length()) {

                        val item = array.getJSONObject(i)

                        newDevices.add(
                            PairedDevice(
                                id = item.optString("id"),
                                uid = item.optString("device_uid"),
                                name = item.optString("device_name"),
                                status = item.optString("status")
                            )
                        )
                    }
                }

                devices = newDevices

            } else {

                showToast(
                    response.optString(
                        "message",
                        "Gagal memuat perangkat"
                    )
                )
            }
        }
    }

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
                                "Perangkat Admin",
                                true
                            )

                            HorizontalDivider(
                                color = Color(0xFF35445C),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )

                            Text(
                                "Perangkat terdaftar: ${devices.size}",
                                color = Cyan,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = { loadDevices() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !loading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan,
                                    contentColor = Navy
                                )
                            ) {
                                Text("Muat Daftar Perangkat")
                            }

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = { createPairingCode() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !loading,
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

                items(devices) { device ->

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Column(
                            Modifier.padding(16.dp)
                        ) {

                            Text(
                                device.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                device.status.uppercase(),
                                color = Cyan,
                                fontSize = 12.sp
                            )

                            Text(
                                "ID: ${device.id}",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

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
                                        .filter { char -> char.isDigit() }
                                        .take(6)
                                },
                                label = {
                                    Text("Kode 6 digit")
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
                                onClick = { connectDevice() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !loading,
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

                item {

                    Text(
                        "Versi prototipe 0.4.0",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }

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
                            "Kode berlaku selama 5 menit. " +
                                "Masukkan kode ini pada perangkat karyawan.",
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

        if (showResultDialog) {

            AlertDialog(
                onDismissRequest = {
                    showResultDialog = false
                },
                containerColor = Panel,
                title = {
                    Text(
                        "DroidLink",
                        color = Color.White
                    )
                },
                text = {
                    Text(
                        resultMessage,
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
