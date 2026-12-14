package com.example.projectaldi.utils

import android.util.Log
import com.example.projectaldi.network.Mahasiswa

object SafeHelper {
    private const val TAG = "DEBUG_SESI11"

    // Mencegah NumberFormatException & IndexOutOfBoundsException secara aman
    fun cariMahasiswaByUrutan(list: List<Mahasiswa>, inputUrutan: String): Result<Mahasiswa> {
        val urutan = inputUrutan.toIntOrNull()
        if (urutan == null || urutan <= 0) {
            Log.w(TAG, "Input urutan tidak valid: '$inputUrutan'")
            return Result.failure(IllegalArgumentException("Masukkan angka urutan minimal 1!"))
        }

        val mahasiswa = list.getOrNull(urutan - 1)
        return if (mahasiswa != null) {
            Log.i(TAG, "Data ditemukan pada urutan ke-$urutan: ${mahasiswa.nama}")
            Result.success(mahasiswa)
        } else {
            Log.e(TAG, "Indeks $urutan di luar batas (Total data: ${list.size})")
            Result.failure(IndexOutOfBoundsException("Data urutan ke-$urutan tidak ditemukan!"))
        }
    }
}
