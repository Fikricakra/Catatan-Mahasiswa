package com.example.catatankuliah.presentation.kategori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.catatankuliah.di.AppContainer

class KategoriViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(KategoriViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return KategoriViewModel(container) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel: ${modelClass.name}"
        )
    }
}
