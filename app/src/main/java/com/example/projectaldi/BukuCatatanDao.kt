package com.example.projectaldi

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface BukuCatatanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatatan(catatan: BukuCatatanEntity)

    @Query("SELECT * FROM buku_catatan ORDER BY id DESC")
    suspend fun getAllCatatan(): List<BukuCatatanEntity>

    @Update
    suspend fun updateCatatan(catatan: BukuCatatanEntity)

    @Delete
    suspend fun deleteCatatan(catatan: BukuCatatanEntity)

    @Query("DELETE FROM buku_catatan WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM buku_catatan WHERE id = :id")
    suspend fun getCatatanById(id: Int): BukuCatatanEntity?
}
