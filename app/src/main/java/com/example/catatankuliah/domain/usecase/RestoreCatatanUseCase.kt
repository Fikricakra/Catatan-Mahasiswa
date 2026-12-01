package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.domain.repository.CatatanRepository

class RestoreCatatanUseCase(
    private val repository: CatatanRepository
) {
    suspend operator fun invoke(catatan: List<Catatan>) {
        repository.restoreAllCatatan(catatan)
    }
}