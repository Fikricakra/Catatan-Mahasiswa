
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class GetTotalCatatanUseCase(
        private val repository: CatatanRepository
) {
    operator fun invoke() = repository.getTotalCatatan()
}
