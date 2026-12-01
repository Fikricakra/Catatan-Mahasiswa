
package com.example.catatankuliah.presentation.settings

import com.example.catatankuliah.ui.theme.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sedangBackup: Boolean = false,
    val sedangRestore: Boolean = false,
    val hasilBackupJson: String? = null,
    val pesan: String? = null
)
