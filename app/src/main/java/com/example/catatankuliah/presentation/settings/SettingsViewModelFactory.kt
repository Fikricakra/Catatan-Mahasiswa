
package com.example.catatankuliah.presentation.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.catatankuliah.domain.usecase.BackupCatatanUseCase
import com.example.catatankuliah.domain.usecase.RestoreCatatanUseCase

class SettingsViewModelFactory(
    private val preferences: SharedPreferences,
    private val backupCatatanUseCase: BackupCatatanUseCase,
    private val restoreCatatanUseCase: RestoreCatatanUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(
                preferences = preferences,
                backupCatatanUseCase = backupCatatanUseCase,
                restoreCatatanUseCase = restoreCatatanUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel: ${modelClass.name}"
        )
    }
}
