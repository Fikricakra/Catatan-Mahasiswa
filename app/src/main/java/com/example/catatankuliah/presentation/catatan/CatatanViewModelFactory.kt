
package com.example.catatankuliah.presentation.catatan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.catatankuliah.di.AppContainer

class CatatanViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(CatatanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CatatanViewModel(container) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
