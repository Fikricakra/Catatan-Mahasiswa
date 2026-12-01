
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class GetCatatanUseCase(
        private val repository: CatatanRepository
) {
    operator fun invoke() = repository.getAllCatatan()
}
