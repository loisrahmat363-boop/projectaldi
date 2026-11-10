package com.example.projectaldi

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buku_catatan")
data class BukuCatatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val kategori: String = "Umum",
    val isi: String,
    val tanggalDibuat: String = ""
)
