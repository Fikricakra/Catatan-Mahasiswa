
package com.example.catatankuliah.domain.usecase

import com.example.catatankuliah.domain.repository.CatatanRepository

class SearchCatatanUseCase(
        private val repository: CatatanRepository
) {
    operator fun invoke(keyword: String) =
            repository.searchCatatan(keyword.trim())
}
