package com.example.projectaldi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectaldi.network.Mahasiswa
import com.example.projectaldi.ui.components.MahasiswaCard
import com.example.projectaldi.ui.theme.ProjectAldiTheme
import com.example.projectaldi.utils.SafeHelper
import com.example.projectaldi.viewmodel.MahasiswaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menyembunyikan Status Bar (jam, baterai, sinyal)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.hide(WindowInsetsCompat.Type.statusBars())
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            ProjectAldiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DirectoryScreen()
                }
            }
        }
    }
}

@Composable
fun DirectoryScreen(viewModel: MahasiswaViewModel = viewModel()) {
    val context = LocalContext.current

    DirectoryContent(
        listMahasiswa = viewModel.listMahasiswa,
        isLoading = viewModel.isLoading,
        errorMessage = viewModel.errorMessage,
        onRetry = { viewModel.fetchMahasiswa() },
        onTambahData = { nama, nim, prodi, semester ->
            viewModel.simpanMahasiswaBaru(nama, nim, prodi, semester)
            Toast.makeText(context, "Menyimpan data...", Toast.LENGTH_SHORT).show()
        },
        onUpdateData = { id, nama, nim, prodi, semester, foto ->
            viewModel.updateMahasiswa(id, nama, nim, prodi, semester, foto)
            Toast.makeText(context, "Memperbarui data...", Toast.LENGTH_SHORT).show()
        },
        onDeleteData = { mhs ->
            viewModel.hapusMahasiswa(mhs.id)
            Toast.makeText(context, "Menghapus ${mhs.nama}...", Toast.LENGTH_SHORT).show()
        },
        onItemClick = { mhs ->
            Toast.makeText(
                context,
                "${mhs.nama} | ${mhs.prodi ?: "-"} (Smt ${mhs.semester ?: "-"})",
                Toast.LENGTH_SHORT
            ).show()
        }
    )
}

@Composable
fun DirectoryContent(
    listMahasiswa: List<Mahasiswa>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onTambahData: (String, String, String, String) -> Unit,
    onUpdateData: (String, String, String, String, String, String?) -> Unit,
    onDeleteData: (Mahasiswa) -> Unit,
    onItemClick: (Mahasiswa) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var indexInput by rememberSaveable { mutableStateOf("") }
    var namaInput by rememberSaveable { mutableStateOf("") }
    var nimInput by rememberSaveable { mutableStateOf("") }
    var prodiInput by rememberSaveable { mutableStateOf("") }
    var semesterInput by rememberSaveable { mutableStateOf("") }

    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingFoto by rememberSaveable { mutableStateOf<String?>(null) }

    fun resetForm() {
        namaInput = ""
        nimInput = ""
        prodiInput = ""
        semesterInput = ""
        editingId = null
        editingFoto = null
    }

    fun tampilkanSnackbar(pesan: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message = pesan, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Trilogi Directory",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // --- PANEL LATIHAN SESI 11: DEFENSIVE CODING ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Cari Mahasiswa Berdasarkan Urutan (Sesi 11)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = indexInput,
                            onValueChange = { indexInput = it },
                            label = { Text("Urutan ke- (1..${listMahasiswa.size})") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                SafeHelper.cariMahasiswaByUrutan(listMahasiswa, indexInput)
                                    .onSuccess { mhs ->
                                        tampilkanSnackbar("Ditemukan: ${mhs.nama} (${mhs.nim})")
                                    }
                                    .onFailure { error ->
                                        tampilkanSnackbar(error.message ?: "Terjadi kesalahan input")
                                    }
                            }
                        ) {
                            Text("Cari")
                        }
                    }
                }
            }

            // --- FORM CRUD (POST & PUT) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (editingId != null)
                        MaterialTheme.colorScheme.tertiaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editingId != null) "Edit Data Mahasiswa (PUT)" else "Tambah Mahasiswa Baru (POST)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = namaInput,
                            onValueChange = { namaInput = it },
                            label = { Text("Nama Lengkap") },
                            modifier = Modifier.weight(1.3f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = nimInput,
                            onValueChange = { nimInput = it },
                            label = { Text("NIM") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prodiInput,
                            onValueChange = { prodiInput = it },
                            label = { Text("Program Studi") },
                            modifier = Modifier.weight(1.3f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = semesterInput,
                            onValueChange = { semesterInput = it },
                            label = { Text("Semester") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (namaInput.isNotBlank() && nimInput.isNotBlank() &&
                                    prodiInput.isNotBlank() && semesterInput.isNotBlank()
                                ) {
                                    if (editingId != null) {
                                        onUpdateData(editingId!!, namaInput, nimInput, prodiInput, semesterInput, editingFoto)
                                    } else {
                                        onTambahData(namaInput, nimInput, prodiInput, semesterInput)
                                    }
                                    resetForm()
                                } else {
                                    tampilkanSnackbar("Semua kolom wajib diisi!")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (editingId != null) "Update Data" else "Simpan ke Server")
                        }

                        if (editingId != null) {
                            OutlinedButton(onClick = { resetForm() }) {
                                Text("Batal")
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // --- 3 WAJIB UI STATES ---
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text("Coba Lagi")
                        }
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listMahasiswa) { mhs ->
                            MahasiswaCard(
                                mahasiswa = mhs,
                                onClick = { onItemClick(mhs) },
                                onEditClick = {
                                    editingId = mhs.id
                                    editingFoto = mhs.foto
                                    namaInput = mhs.nama
                                    nimInput = mhs.nim
                                    prodiInput = mhs.prodi ?: ""
                                    semesterInput = mhs.semester ?: ""
                                },
                                onDeleteClick = { onDeleteData(mhs) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DirectoryPreview() {
    ProjectAldiTheme {
        DirectoryContent(
            listMahasiswa = listOf(
                Mahasiswa(id = "1", nama = "Alita Putri", nim = "22105001", prodi = "Sistem Informasi", semester = "5"),
                Mahasiswa(id = "2", nama = "Budi Santoso", nim = "22105002", prodi = "Teknik Informatika", semester = "3")
            ),
            isLoading = false,
            errorMessage = null,
            onRetry = {},
            onTambahData = { _, _, _, _ -> },
            onUpdateData = { _, _, _, _, _, _ -> },
            onDeleteData = {},
            onItemClick = {}
        )
    }
}
