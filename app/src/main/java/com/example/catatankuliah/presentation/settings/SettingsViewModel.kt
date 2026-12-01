
package com.example.catatankuliah.presentation.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.data.backup.CatatanJsonConverter
import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.domain.usecase.BackupCatatanUseCase
import com.example.catatankuliah.domain.usecase.RestoreCatatanUseCase
import com.example.catatankuliah.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferences: SharedPreferences,
    private val backupCatatanUseCase: BackupCatatanUseCase,
    private val restoreCatatanUseCase: RestoreCatatanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(themeMode = bacaTema())
    )

    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.PilihTema -> ubahTema(event.tema)

            SettingsEvent.BackupData -> backupData()

            is SettingsEvent.RestoreData -> restoreData(event.catatan)

            is SettingsEvent.BackupFileSelesai -> {
                _uiState.update {
                    it.copy(
                        hasilBackupJson = null,
                        pesan = event.pesan,
                        sedangBackup = false
                    )
                }
            }

            SettingsEvent.BersihkanHasilBackup -> {
                _uiState.update {
                    it.copy(
                        hasilBackupJson = null,
                        sedangBackup = false
                    )
                }
            }

            is SettingsEvent.TampilkanPesan -> {
                _uiState.update {
                    it.copy(pesan = event.pesan)
                }
            }

            SettingsEvent.BersihkanPesan -> {
                _uiState.update {
                    it.copy(pesan = null)
                }
            }
        }
    }

    private fun bacaTema(): ThemeMode {
        val namaTema = preferences.getString(
            KEY_THEME_MODE,
            ThemeMode.SYSTEM.name
        ) ?: ThemeMode.SYSTEM.name

        return runCatching {
            ThemeMode.valueOf(namaTema)
        }.getOrDefault(ThemeMode.SYSTEM)
    }

    private fun ubahTema(tema: ThemeMode) {
        val berhasil = preferences.edit()
            .putString(KEY_THEME_MODE, tema.name)
            .commit()

        _uiState.update {
            if (berhasil) {
                it.copy(themeMode = tema, pesan = null)
            } else {
                it.copy(pesan = "Gagal menyimpan pengaturan tema.")
            }
        }
    }

    private fun backupData() {
        if (_uiState.value.sedangBackup) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangBackup = true,
                    hasilBackupJson = null,
                    pesan = null
                )
            }

            try {
                val data = backupCatatanUseCase()

                if (data.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            sedangBackup = false,
                            pesan = "Belum ada catatan untuk dicadangkan."
                        )
                    }
                    return@launch
                }

                val json = CatatanJsonConverter.encode(data)

                _uiState.update {
                    it.copy(
                        sedangBackup = false,
                        hasilBackupJson = json,
                        pesan = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangBackup = false,
                        pesan = e.message ?: "Gagal membuat backup."
                    )
                }
            }
        }
    }

    private fun restoreData(catatan: List<Catatan>) {
        if (_uiState.value.sedangRestore) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangRestore = true,
                    pesan = null
                )
            }

            try {
                restoreCatatanUseCase(catatan)

                _uiState.update {
                    it.copy(
                        sedangRestore = false,
                        pesan = "${catatan.size} catatan berhasil dipulihkan."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangRestore = false,
                        pesan = e.message ?: "Gagal memulihkan data."
                    )
                }
            }
        }
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
