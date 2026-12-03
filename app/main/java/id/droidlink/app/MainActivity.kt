package id.droidlink.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DroidLinkApp() }
    }
}

private data class Feature(val title: String, val subtitle: String, val icon: ImageVector, val state: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroidLinkApp() {
    val features = listOf(
        Feature("Transfer file", "Kirim dokumen dan file", Icons.Default.Folder, "Tahap berikutnya"),
        Feature("Foto & video", "Pilih media yang dibagikan", Icons.Default.PhotoLibrary, "Tahap berikutnya"),
        Feature("Screen mirroring", "Tampilkan layar dengan izin", Icons.Default.ScreenShare, "Perlu persetujuan"),
        Feature("Remote control", "Kontrol dengan izin pengguna", Icons.Default.TouchApp, "Perlu konfigurasi khusus"),
        Feature("Notifikasi", "Pilih notifikasi yang disinkronkan", Icons.Default.Notifications, "Perlu izin akses"),
        Feature("SMS", "Akses sesuai izin dan kebijakan Android", Icons.Default.Message, "Perlu izin khusus"),
        Feature("Aplikasi", "Informasi aplikasi di perangkat", Icons.Default.Apps, "Dibatasi Android"),
        Feature("Koneksi internet", "Akses jarak jauh terenkripsi", Icons.Default.Public, "Perlu server")
    )
    var selectedTab by remember { mutableStateOf(0) }
    var pairingCode by remember { mutableStateOf("") }
    var deviceLabel by remember { mutableStateOf("Samsung Galaxy S26") }
    var role by remember { mutableStateOf("Pengendali — Note 20") }
    var showInfo by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF2457D6))) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("DroidLink", style = MaterialTheme.typography.titleLarge)
                            Text("Hubungkan perangkat Android", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = { IconButton(onClick = { showInfo = true }) { Icon(Icons.Default.Info, "Informasi") } }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("Beranda") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.Devices, null) }, label = { Text("Perangkat") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.Security, null) }, label = { Text("Keamanan") })
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    features = features,
                    pairingCode = pairingCode,
                    onCodeChange = { pairingCode = it.filter(Char::isLetterOrDigit).take(8) },
                    deviceLabel = deviceLabel,
                    onDeviceChange = { deviceLabel = it },
                    role = role,
                    onRoleChange = { role = it }
                )
                1 -> DevicesScreen(Modifier.padding(padding))
                else -> SecurityScreen(Modifier.padding(padding))
            }
            if (showInfo) {
                AlertDialog(
                    onDismissRequest = { showInfo = false },
                    confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Tutup") } },
                    title = { Text("Tentang DroidLink") },
                    text = { Text("Prototype versi 0.2.0. Pairing, transfer, dan remote access belum aktif karena masih memerlukan layanan koneksi dan backend. Tidak ada akses tersembunyi.") }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    features: List<Feature>,
    pairingCode: String,
    onCodeChange: (String) -> Unit,
    deviceLabel: String,
    onDeviceChange: (String) -> Unit,
    role: String,
    onRoleChange: (String) -> Unit
) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Link, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Pasangkan perangkat", style = MaterialTheme.typography.titleLarge)
                }
                Text("Pengujian awal: Note 20 sebagai pengendali dan S26 sebagai perangkat tujuan.")
                OutlinedTextField(value = role, onValueChange = onRoleChange, label = { Text("Peran perangkat ini") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = deviceLabel, onValueChange = onDeviceChange, label = { Text("Nama perangkat tujuan") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = pairingCode, onValueChange = onCodeChange, label = { Text("Kode pairing dari perangkat tujuan") }, placeholder = { Text("Kode 6–8 karakter") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Button(onClick = { }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.QrCodeScanner, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hubungkan perangkat (belum aktif)")
                }
                Text("Status: belum terhubung", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Fitur DroidLink", style = MaterialTheme.typography.titleLarge)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(features) { f ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(f.icon, null, tint = MaterialTheme.colorScheme.primary)
                        Text(f.title, style = MaterialTheme.typography.titleMedium)
                        Text(f.subtitle, style = MaterialTheme.typography.bodySmall, minLines = 2)
                        Text(f.state, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevicesScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Perangkat", style = MaterialTheme.typography.headlineSmall)
        DeviceCard("Samsung Galaxy Note 20", "Perangkat pengendali yang direncanakan", Icons.Default.Smartphone)
        DeviceCard("Samsung Galaxy S26", "Perangkat tujuan yang direncanakan", Icons.Default.PhoneAndroid)
        Text("Kedua perangkat belum dipasangkan. Pairing baru akan aktif setelah layanan koneksi dibangun.", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DeviceCard(name: String, description: String, icon: ImageVector) {
    Card {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodySmall)
            }
            AssistChip(onClick = {}, label = { Text("Belum aktif") })
        }
    }
}

@Composable
private fun SecurityScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Keamanan & izin", style = MaterialTheme.typography.headlineSmall)
        SecurityItem("Persetujuan pemilik", "Setiap perangkat harus menyetujui pairing dan sesi akses.")
        SecurityItem("Enkripsi koneksi", "Koneksi internet dirancang memakai TLS dan enkripsi peer-to-peer.")
        SecurityItem("Kontrol sesi", "Pengguna dapat melihat sesi aktif dan memutus koneksi kapan saja.")
        SecurityItem("Izin Android", "Layar, notifikasi, SMS, dan Accessibility memerlukan izin terpisah.")
        SecurityItem("Privasi", "Tidak ada perekaman layar atau pengambilan data secara diam-diam.")
    }
}

@Composable
private fun SecurityItem(title: String, detail: String) {
    Card {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Text(detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
