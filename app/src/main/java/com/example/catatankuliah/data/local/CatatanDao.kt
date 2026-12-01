
package com.example.catatankuliah.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {

    @Query("SELECT * FROM catatan ORDER BY updatedAt DESC")
    fun getAllCatatan(): Flow<List<CatatanEntity>>

    // Mengambil seluruh data untuk proses backup
    @Query("SELECT * FROM catatan ORDER BY id ASC")
    suspend fun getAllCatatanList(): List<CatatanEntity>

    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun getCatatanById(id: Int): CatatanEntity?

    @Query("""
        SELECT * FROM catatan
        WHERE judul LIKE '%' || :keyword || '%'
        OR isi LIKE '%' || :keyword || '%'
        ORDER BY updatedAt DESC
    """)
    fun searchCatatan(keyword: String): Flow<List<CatatanEntity>>

    @Query("""
        SELECT * FROM catatan
        WHERE kategori = :kategori
        ORDER BY updatedAt DESC
    """)
    fun getCatatanByKategori(
        kategori: String
    ): Flow<List<CatatanEntity>>

    @Query("SELECT COUNT(*) FROM catatan")
    fun getTotalCatatan(): Flow<Int>

    @Query("SELECT DISTINCT kategori FROM catatan ORDER BY kategori ASC")
    fun getAllKategori(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatatan(catatan: CatatanEntity): Long

    // Menyimpan banyak catatan sekaligus
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCatatan(
        catatan: List<CatatanEntity>
    ): List<Long>

    @Update
    suspend fun updateCatatan(catatan: CatatanEntity)

    @Delete
    suspend fun deleteCatatan(catatan: CatatanEntity)

    @Query("DELETE FROM catatan")
    suspend fun deleteAllCatatan()

    // Restore dengan mengganti seluruh data secara atomik
    @Transaction
    suspend fun replaceAllCatatan(
        catatan: List<CatatanEntity>
    ) {
        deleteAllCatatan()
        insertAllCatatan(catatan)
    }
}
