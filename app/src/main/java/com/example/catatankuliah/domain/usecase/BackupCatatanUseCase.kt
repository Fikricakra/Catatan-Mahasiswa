package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class BackupCatatanUseCase(
    private val repository: CatatanRepository
) {
    suspend operator fun invoke() =
        repository.getAllCatatanForBackup()
}