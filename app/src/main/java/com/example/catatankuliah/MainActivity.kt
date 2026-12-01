
package com.example.catatankuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.data.backup.CatatanJsonConverter
import com.example.catatankuliah.domain.model.Catatan
import com.example.catatankuliah.presentation.navigation.AppNavigation
import com.example.catatankuliah.presentation.settings.SettingsEvent
import com.example.catatankuliah.presentation.settings.SettingsViewModel
import com.example.catatankuliah.presentation.settings.SettingsViewModelFactory
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {

    private val preferences by lazy {
        getSharedPreferences("catatan_preferences", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val app = application as CatatanApplication

            val factory = remember {
                SettingsViewModelFactory(
                    preferences = preferences,
                    backupCatatanUseCase = app.container.backupCatatanUseCase,
                    restoreCatatanUseCase = app.container.restoreCatatanUseCase
                )
            }

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = factory
            )

            val state by settingsViewModel.uiState.collectAsState()

            var pendingRestore by remember {
                mutableStateOf<List<Catatan>?>(null)
            }

            // Pemilih lokasi penyimpanan backup
            val backupLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                val json = state.hasilBackupJson

                if (uri == null) {
                    settingsViewModel.onEvent(
                        SettingsEvent.BersihkanHasilBackup
                    )
                } else if (json != null) {
                    lifecycleScope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                contentResolver.openOutputStream(uri)?.use {
                                    it.write(json.toByteArray(Charsets.UTF_8))
                                } ?: error("Tidak dapat membuka file tujuan.")
                            }
                        }

                        settingsViewModel.onEvent(
                            SettingsEvent.BackupFileSelesai(
                                result.fold(
                                    onSuccess = {
                                        "Backup berhasil disimpan."
                                    },
                                    onFailure = {
                                        "Gagal menyimpan backup: ${it.message}"
                                    }
                                )
                            )
                        )
                    }
                }
            }

            // Pemilih file JSON untuk restore
            val restoreLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    lifecycleScope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                val json = contentResolver
                                    .openInputStream(uri)
                                    ?.bufferedReader(Charsets.UTF_8)
                                    ?.use { it.readText() }
                                    ?: error("Tidak dapat membaca file.")

                                CatatanJsonConverter.decode(json)
                            }
                        }

                        result.onSuccess { catatan ->
                            if (catatan.isEmpty()) {
                                settingsViewModel.onEvent(
                                    SettingsEvent.TampilkanPesan(
                                        "File backup tidak memiliki catatan."
                                    )
                                )
                            } else {
                                pendingRestore = catatan
                            }
                        }.onFailure { error ->
                            settingsViewModel.onEvent(
                                SettingsEvent.TampilkanPesan(
                                    error.message ?: "File backup tidak valid."
                                )
                            )
                        }
                    }
                }
            }

            // Membuka pemilih lokasi setelah JSON siap
            LaunchedEffect(state.hasilBackupJson) {
                if (state.hasilBackupJson != null) {
                    backupLauncher.launch("catatan_kuliah_backup.json")
                }
            }

            CatatanKuliahTheme(themeMode = state.themeMode) {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        themeMode = state.themeMode,
                        onThemeModeChange = {
                            settingsViewModel.onEvent(
                                SettingsEvent.PilihTema(it)
                            )
                        },
                        onBackupClick = {
                            settingsViewModel.onEvent(
                                SettingsEvent.BackupData
                            )
                        },
                        onRestoreClick = {
                            restoreLauncher.launch(
                                arrayOf("application/json", "text/json")
                            )
                        },
                        restoreCount = pendingRestore?.size ?: 0,

                        onConfirmRestore = {
                            val catatanUntukRestore = pendingRestore
                            pendingRestore = null

                            if (catatanUntukRestore != null) {
                                lifecycleScope.launch {

                                    // Backup data lama sebelum Restore
                                    val backupResult = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val dataLama = app.container.backupCatatanUseCase()

                                            if (dataLama.isNotEmpty()) {
                                                val backupJson =
                                                    CatatanJsonConverter.encode(dataLama)

                                                val backupDirectory = File(
                                                    filesDir,
                                                    "backup"
                                                )

                                                if (
                                                    !backupDirectory.exists() &&
                                                    !backupDirectory.mkdirs()
                                                ) {
                                                    error(
                                                        "Gagal membuat folder backup internal."
                                                    )
                                                }

                                                val timestamp = System.currentTimeMillis()

                                                val backupFile = File(
                                                    backupDirectory,
                                                    "backup_sebelum_restore_$timestamp.json"
                                                )

                                                val temporaryFile = File(
                                                    backupDirectory,
                                                    ".backup_$timestamp.tmp"
                                                )

                                                temporaryFile.writeText(
                                                    backupJson,
                                                    Charsets.UTF_8
                                                )

                                                if (!temporaryFile.renameTo(backupFile)) {
                                                    temporaryFile.delete()
                                                    error(
                                                        "Gagal menyimpan backup otomatis."
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Restore hanya dijalankan jika backup berhasil
                                    backupResult.fold(
                                        onSuccess = {
                                            settingsViewModel.onEvent(
                                                SettingsEvent.RestoreData(
                                                    catatanUntukRestore
                                                )
                                            )
                                        },
                                        onFailure = { error ->
                                            settingsViewModel.onEvent(
                                                SettingsEvent.TampilkanPesan(
                                                    "Restore dibatalkan. Backup otomatis gagal: " +
                                                            (error.message ?: "Kesalahan tidak diketahui.")
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        },

                        onCancelRestore = {
                            pendingRestore = null
                        }
                    )
                }
            }
        }
    }
}
