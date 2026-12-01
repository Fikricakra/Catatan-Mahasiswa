
package com.example.catatankuliah.presentation.settings

import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.ui.theme.ThemeMode

sealed interface SettingsEvent {
    data class PilihTema(val tema: ThemeMode) : SettingsEvent

    data object BackupData : SettingsEvent

    data class RestoreData(
        val catatan: List<Catatan>
    ) : SettingsEvent

    data class BackupFileSelesai(
        val pesan: String
    ) : SettingsEvent

    data object BersihkanHasilBackup : SettingsEvent

    data class TampilkanPesan(
        val pesan: String
    ) : SettingsEvent

    data object BersihkanPesan : SettingsEvent
}
