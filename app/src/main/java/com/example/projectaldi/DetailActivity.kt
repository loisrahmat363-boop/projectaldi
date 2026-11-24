package com.example.projectaldi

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectaldi.ui.theme.ProjectAldiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Menerima data melalui Explicit Intent
        val noteId = intent.getIntExtra("NOTE_ID", -1)

        setContent {
            ProjectAldiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DetailScreen(
                        noteId = noteId,
                        onBack = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    noteId: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getDatabase(context).bukuCatatanDao() }

    // Penanganan rotasi layar (Activity Recreation / Ephemeral State Loss) menggunakan rememberSaveable
    var judul by rememberSaveable { mutableStateOf("") }
    var kategori by rememberSaveable { mutableStateOf("Umum") }
    var isi by rememberSaveable { mutableStateOf("") }

    // State validasi form di sisi klien (Client-Side Validation & Reactive UI)
    var judulError by rememberSaveable { mutableStateOf<String?>(null) }
    var kategoriError by rememberSaveable { mutableStateOf<String?>(null) }
    var isiError by rememberSaveable { mutableStateOf<String?>(null) }

    var isLoaded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        if (noteId != -1 && !isLoaded) {
            withContext(Dispatchers.IO) {
                val note = dao.getCatatanById(noteId)
                if (note != null) {
                    withContext(Dispatchers.Main) {
                        judul = note.judul
                        kategori = note.kategori
                        isi = note.isi
                        isLoaded = true
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (noteId == -1) "Tambah Catatan Baru" else "Edit Catatan",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Beranda"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Box Header Komponen UI
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_note_logo),
                        contentDescription = "Logo Form Catatan",
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (noteId == -1) "Form Catatan Baru" else "Form Edit Catatan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Lengkapi judul, kategori, dan isi catatan di bawah ini.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Client-side Validation & Reactive UI: Judul Input
            OutlinedTextField(
                value = judul,
                onValueChange = {
                    judul = it
                    if (it.isNotBlank()) judulError = null
                },
                label = { Text("Judul Catatan") },
                isError = judulError != null,
                supportingText = { judulError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Client-side Validation & Reactive UI: Kategori Input
            OutlinedTextField(
                value = kategori,
                onValueChange = {
                    kategori = it
                    if (it.isNotBlank()) kategoriError = null
                },
                label = { Text("Kategori (mis. Kuliah, Tugas, Pribadi)") },
                isError = kategoriError != null,
                supportingText = { kategoriError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Client-side Validation & Reactive UI: Isi Input
            OutlinedTextField(
                value = isi,
                onValueChange = {
                    isi = it
                    if (it.isNotBlank()) isiError = null
                },
                label = { Text("Isi Catatan") },
                isError = isiError != null,
                supportingText = { isiError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Defensive Programming: Validation Check Sebelum Simpan Database
            Button(
                onClick = {
                    var valid = true

                    val judulTrim = judul.trim()
                    val kategoriTrim = kategori.trim()
                    val isiTrim = isi.trim()

                    if (judulTrim.isEmpty()) {
                        judulError = "Judul catatan tidak boleh kosong!"
                        valid = false
                    }
                    if (kategoriTrim.isEmpty()) {
                        kategoriError = "Kategori tidak boleh kosong!"
                        valid = false
                    }
                    if (isiTrim.isEmpty()) {
                        isiError = "Isi catatan tidak boleh kosong!"
                        valid = false
                    }

                    if (!valid) {
                        Toast.makeText(context, "Silakan lengkapi data yang belum valid!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val tanggal = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

                    scope.launch {
                        withContext(Dispatchers.IO) {
                            if (noteId == -1) {
                                dao.insertCatatan(
                                    BukuCatatanEntity(
                                        judul = judulTrim,
                                        kategori = kategoriTrim,
                                        isi = isiTrim,
                                        tanggalDibuat = tanggal
                                    )
                                )
                            } else {
                                dao.updateCatatan(
                                    BukuCatatanEntity(
                                        id = noteId,
                                        judul = judulTrim,
                                        kategori = kategoriTrim,
                                        isi = isiTrim,
                                        tanggalDibuat = tanggal
                                    )
                                )
                            }
                        }
                        Toast.makeText(
                            context,
                            if (noteId == -1) "Catatan berhasil disimpan!" else "Catatan berhasil diperbarui!",
                            Toast.LENGTH_SHORT
                        ).show()
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (noteId == -1) "Simpan Catatan" else "Update Catatan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
