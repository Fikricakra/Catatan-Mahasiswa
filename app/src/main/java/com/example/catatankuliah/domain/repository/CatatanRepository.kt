package com.example.catatankuliah.domain.repository

import com.example.catatankuliah.domain.model.Catatan
import kotlinx.coroutines.flow.Flow

interface CatatanRepository {

    fun getAllCatatan(): Flow<List<Catatan>>

    suspend fun getCatatanById(id: Int): Catatan?

    fun searchCatatan(keyword: String): Flow<List<Catatan>>

    fun getCatatanByKategori(kategori: String): Flow<List<Catatan>>

    fun getTotalCatatan(): Flow<Int>

    fun getAllKategori(): Flow<List<String>>

    suspend fun simpanCatatan(catatan: Catatan)

    suspend fun hapusCatatan(catatan: Catatan)

    suspend fun hapusSemuaCatatan()

    // Backup dan Restore
    suspend fun getAllCatatanForBackup(): List<Catatan>

    suspend fun restoreAllCatatan(catatan: List<Catatan>)
}