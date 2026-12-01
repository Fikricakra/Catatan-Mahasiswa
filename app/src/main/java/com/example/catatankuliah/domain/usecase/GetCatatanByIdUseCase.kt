
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class GetCatatanByIdUseCase(
        private val repository: CatatanRepository
) {
    suspend operator fun invoke(id: Int) =
            repository.getCatatanById(id)
}
