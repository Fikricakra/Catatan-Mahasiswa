
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.domain.repository.CatatanRepository

class SaveCatatanUseCase(
        private val repository: CatatanRepository
) {
    suspend operator fun invoke(catatan: Catatan) {
        require(catatan.judul.isNotBlank()) {
            "Judul catatan tidak boleh kosong"
        }

        repository.simpanCatatan(
                catatan.copy(
                        judul = catatan.judul.trim(),
                        isi = catatan.isi.trim(),
                        kategori = catatan.kategori.trim()
                                .ifBlank { "Umum" }
            )
        )
    }
}
