
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class GetKategoriUseCase(
        private val repository: CatatanRepository
) {
    operator fun invoke() = repository.getAllKategori()
}
