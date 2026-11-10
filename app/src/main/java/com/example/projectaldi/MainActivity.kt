package com.example.projectaldi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectaldi.ui.theme.ProjectAldiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
}

@Composable
fun BukuCatatanScreen() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).bukuCatatanDao() }
    val scope = rememberCoroutineScope()

    var judul by rememberSaveable { mutableStateOf("") }
    var kategori by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }

    var judulError by rememberSaveable { mutableStateOf<String?>(null) }
    var kategoriError by rememberSaveable { mutableStateOf<String?>(null) }
    var isiError by rememberSaveable { mutableStateOf<String?>(null) }

    var idEdit by rememberSaveable { mutableStateOf<Int?>(null) }
    var idHapus by rememberSaveable { mutableStateOf<Int?>(null) }

    val daftarCatatan = remember { mutableStateListOf<BukuCatatanEntity>() }

    suspend fun muatUlang() {
        val data = withContext(Dispatchers.IO) {
            dao.getAllCatatan()
        }
        daftarCatatan.clear()
        daftarCatatan.addAll(data)
    }

    fun resetForm() {
        judul = ""
        kategori = ""
        isi = ""
        judulError = null
        kategoriError = null
        isiError = null
        idEdit = null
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
                            if (idEdit == id) resetForm()
                            muatUlang()
                            Toast.makeText(context, "Catatan dihapus", Toast.LENGTH_SHORT).show()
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
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (idEdit == null) "Tambah Catatan" else "Edit Catatan",
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        HorizontalDivider()

        OutlinedTextField(
            value = judul,
            onValueChange = {
                judul = it
                judulError = null
            },
            label = { Text("Judul") },
            isError = judulError != null,
            supportingText = { judulError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = kategori,
            onValueChange = {
                kategori = it
                kategoriError = null
            },
            label = { Text("Kategori (mis. Kuliah, Pribadi)") },
            isError = kategoriError != null,
            supportingText = { kategoriError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = isi,
            onValueChange = {
                isi = it
                isiError = null
            },
            label = { Text("Isi Catatan") },
            minLines = 2,
            isError = isiError != null,
            supportingText = { isiError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    var isValid = true
                    if (judul.isBlank()) {
                        judulError = "Judul wajib diisi!"
                        isValid = false
                    }
                    if (kategori.isBlank()) {
                        kategoriError = "Kategori wajib diisi!"
                        isValid = false
                    }
                    if (isi.isBlank()) {
                        isiError = "Isi catatan wajib diisi!"
                        isValid = false
                    }
                    if (!isValid) return@Button

                    val sedangEdit = idEdit
                    val judulFinal = judul.trim()
                    val kategoriFinal = kategori.trim()
                    val isiFinal = isi.trim()
                    val tanggalLama = daftarCatatan.firstOrNull { it.id == sedangEdit }?.tanggalDibuat
                    val tanggalBaru = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())

                    scope.launch {
                        withContext(Dispatchers.IO) {
                            if (sedangEdit == null) {
                                dao.insertCatatan(
                                    BukuCatatanEntity(
                                        judul = judulFinal,
                                        isi = isiFinal,
                                        kategori = kategoriFinal,
                                        tanggalDibuat = tanggalBaru
                                    )
                                )
                            } else {
                                dao.updateCatatan(
                                    BukuCatatanEntity(
                                        id = sedangEdit,
                                        judul = judulFinal,
                                        isi = isiFinal,
                                        kategori = kategoriFinal,
                                        tanggalDibuat = tanggalLama ?: tanggalBaru
                                    )
                                )
                            }
                        }
                        muatUlang()
                        resetForm()
                        Toast.makeText(
                            context,
                            if (sedangEdit == null) "Catatan tersimpan" else "Catatan diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (idEdit == null) "Simpan Catatan" else "Perbarui Catatan")
            }

            if (idEdit != null) {
                OutlinedButton(onClick = { resetForm() }) {
                    Text("Batal")
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Daftar Catatan (${daftarCatatan.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (daftarCatatan.isEmpty()) {
            Text(
                text = "Belum ada catatan",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(daftarCatatan, key = { it.id }) { catatan ->
                    CatatanCard(
                        catatan = catatan,
                        onEdit = {
                            judul = catatan.judul
                            kategori = catatan.kategori
                            isi = catatan.isi
                            judulError = null
                            kategoriError = null
                            isiError = null
                            idEdit = catatan.id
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = catatan.judul,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${catatan.kategori} • ${catatan.tanggalDibuat}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = catatan.isi,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }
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
