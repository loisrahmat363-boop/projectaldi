package com.example.projectaldi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectaldi.ui.theme.ProjectAldiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectAldiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BukuCatatanScreen()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning from DetailActivity
    }
}

@Composable
fun BukuCatatanScreen() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).bukuCatatanDao() }
    val scope = rememberCoroutineScope()

    var idHapus by rememberSaveable { mutableStateOf<Int?>(null) }
    val daftarCatatan = remember { mutableStateListOf<BukuCatatanEntity>() }

    fun muatUlang() {
        scope.launch {
            val data = withContext(Dispatchers.IO) {
                dao.getAllCatatan()
            }
            daftarCatatan.clear()
            daftarCatatan.addAll(data)
        }
    }

    LaunchedEffect(Unit) {
        muatUlang()
    }

    // Dialog Konfirmasi Hapus
    idHapus?.let { id ->
        val target = daftarCatatan.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { idHapus = null },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus catatan \"${target?.judul ?: ""}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        idHapus = null
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                dao.deleteById(id)
                            }
                            muatUlang()
                            Toast.makeText(context, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Ya, Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { idHapus = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Box Header dengan Gambar & Komponen UI (Row, Column, Text, Image)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_note_logo),
                    contentDescription = "Logo Aplikasi Catatan",
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Aplikasi Buku Catatan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Kelola catatan harian Anda dengan mudah",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Tombol Tambah Catatan Baru (Menggunakan Explicit Intent ke DetailActivity)
        Button(
            onClick = {
                val intent = Intent(context, DetailActivity::class.java).apply {
                    putExtra("NOTE_ID", -1)
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("+ Tambah Catatan Baru", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar Catatan (${daftarCatatan.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = { muatUlang() }) {
                Text("Refresh")
            }
        }

        if (daftarCatatan.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada catatan.\nKlik tombol di atas untuk menambah!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(daftarCatatan, key = { it.id }) { catatan ->
                    CatatanCard(
                        catatan = catatan,
                        onEdit = {
                            // Explicit Intent ke DetailActivity untuk mengedit catatan
                            val intent = Intent(context, DetailActivity::class.java).apply {
                                putExtra("NOTE_ID", catatan.id)
                            }
                            context.startActivity(intent)
                        },
                        onDelete = {
                            idHapus = catatan.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CatatanCard(
    catatan: BukuCatatanEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = catatan.judul,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = catatan.kategori,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = catatan.tanggalDibuat,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = catatan.isi,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDelete) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Preview Buku Catatan")
@Composable
fun BukuCatatanScreenPreview() {
    ProjectAldiTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            BukuCatatanScreen()
        }
    }
}
