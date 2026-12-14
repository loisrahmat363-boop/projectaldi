package com.example.projectaldi.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectaldi.network.ApiClient
import com.example.projectaldi.network.Mahasiswa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.UnknownHostException

class MahasiswaViewModel : ViewModel() {
    var listMahasiswa by mutableStateOf<List<Mahasiswa>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchMahasiswa()
    }

    fun fetchMahasiswa() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.instance.getAllMahasiswa()
                if (response.isSuccessful) {
                    listMahasiswa = (response.body() ?: emptyList()).reversed()
                } else {
                    errorMessage = "Server Error: HTTP ${response.code()}"
                    Log.e("API_ERROR", "HTTP ${response.code()} saat GET")
                }
            } catch (e: UnknownHostException) {
                errorMessage = "Tidak ada koneksi internet."
                Log.e("API_ERROR", "Offline / UnknownHost", e)
            } catch (e: Exception) {
                errorMessage = "Gagal memuat data: ${e.localizedMessage}"
                Log.e("API_ERROR", "Exception saat GET", e)
            } finally {
                isLoading = false
            }
        }
    }

    fun simpanMahasiswaBaru(nama: String, nim: String, prodi: String, semester: String) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val dataBaru = Mahasiswa(
                    nama = nama,
                    nim = nim,
                    prodi = prodi,
                    semester = semester,
                    foto = "https://i.pravatar.cc/150?u=$nim"
                )
                val response = ApiClient.instance.tambahMahasiswa(dataBaru)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                } else {
                    errorMessage = "Gagal menyimpan data (HTTP ${response.code()})"
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = "Error POST: ${e.localizedMessage}"
                isLoading = false
            }
        }
    }

    fun updateMahasiswa(id: String, nama: String, nim: String, prodi: String, semester: String, fotoLama: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val dataUpdate = Mahasiswa(
                    id = id,
                    nama = nama,
                    nim = nim,
                    prodi = prodi,
                    semester = semester,
                    foto = fotoLama ?: "https://i.pravatar.cc/150?u=$nim"
                )
                val response = ApiClient.instance.updateMahasiswa(id, dataUpdate)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                } else {
                    errorMessage = "Gagal memperbarui data (HTTP ${response.code()})"
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = "Error PUT: ${e.localizedMessage}"
                isLoading = false
            }
        }
    }

    fun hapusMahasiswa(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val response = ApiClient.instance.hapusMahasiswa(id)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                } else {
                    errorMessage = "Gagal menghapus data (HTTP ${response.code()})"
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = "Error DELETE: ${e.localizedMessage}"
                isLoading = false
            }
        }
    }
}
