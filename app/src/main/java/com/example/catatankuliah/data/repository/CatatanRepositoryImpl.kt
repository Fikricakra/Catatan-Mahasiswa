package com.example.catatankuliah.data.repository

import com.example.catatankuliah.data.local.CatatanDao
import com.example.catatankuliah.data.local.CatatanEntity
import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.domain.repository.CatatanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first


class CatatanRepositoryImpl(
        private val dao: CatatanDao
) : CatatanRepository {

    // Entity ke Domain Model
    private fun CatatanEntity.toDomain(): Catatan {
        return Catatan(
                id = id,
                judul = judul,
                isi = isi,
                kategori = kategori,
                createdAt = createdAt,
                updatedAt = updatedAt
        )
    }

    // Domain Model ke Entity
    private fun Catatan.toEntity(): CatatanEntity {
        return CatatanEntity(
                id = id,
                judul = judul,
                isi = isi,
                kategori = kategori,
                createdAt = createdAt,
                updatedAt = updatedAt
        )
    }

    override fun getAllCatatan(): Flow<List<Catatan>> {
        return dao.getAllCatatan().map { daftar ->
                daftar.map { it.toDomain() }
        }
    }

    override suspend fun getCatatanById(id: Int): Catatan? {
    return dao.getCatatanById(id)?.toDomain()
    }

    override fun searchCatatan(
            keyword: String
    ): Flow<List<Catatan>> {
        return dao.searchCatatan(keyword).map { daftar ->
                daftar.map { it.toDomain() }
        }
    }

    override fun getCatatanByKategori(
            kategori: String
    ): Flow<List<Catatan>> {
        return dao.getCatatanByKategori(kategori).map { daftar ->
                daftar.map { it.toDomain() }
        }
    }

    override fun getTotalCatatan(): Flow<Int> {
        return dao.getTotalCatatan()
    }

    override fun getAllKategori(): Flow<List<String>> {
        return dao.getAllKategori()
    }


    override suspend fun simpanCatatan(catatan: Catatan) {
        val waktuSekarang = System.currentTimeMillis()

        if (catatan.id == 0) {

            val dataBaru = catatan.copy(
                createdAt = waktuSekarang,
                updatedAt = waktuSekarang
            )

            dao.insertCatatan(dataBaru.toEntity())

        } else {

            val dataLama = dao.getCatatanById(catatan.id)
                ?: return

            val dataUpdate = catatan.copy(
                createdAt = dataLama.createdAt,
                updatedAt = waktuSekarang
            )

            dao.updateCatatan(dataUpdate.toEntity())
        }
    }

    override suspend fun hapusCatatan(catatan: Catatan) {
        dao.deleteCatatan(catatan.toEntity())
    }

    override suspend fun hapusSemuaCatatan() {
        dao.deleteAllCatatan()
    }


    // Mengambil seluruh catatan untuk backup
    override suspend fun getAllCatatanForBackup(): List<Catatan> {
        return dao.getAllCatatan()
            .first()
            .map { it.toDomain() }
    }

    // Mengganti seluruh data saat restore
    override suspend fun restoreAllCatatan(catatan: List<Catatan>) {
        val dataEntity = catatan.map { it.toEntity() }
        dao.replaceAllCatatan(dataEntity)
    }
}
