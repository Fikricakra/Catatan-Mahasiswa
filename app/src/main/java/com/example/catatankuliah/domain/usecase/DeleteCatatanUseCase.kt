
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.domain.repository.CatatanRepository

class DeleteCatatanUseCase(
        private val repository: CatatanRepository
) {
    suspend operator fun invoke(catatan: Catatan) {
        repository.hapusCatatan(catatan)
    }
}
