
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class GetCatatanByKategoriUseCase(
        private val repository: CatatanRepository
) {
    operator fun invoke(kategori: String) =
            repository.getCatatanByKategori(kategori)
}
