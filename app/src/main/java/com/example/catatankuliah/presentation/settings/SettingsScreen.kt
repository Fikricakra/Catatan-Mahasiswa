
package com.example.catatankuliah.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catatankuliah.ui.theme.ThemeMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    restoreCount: Int,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Pengaturan",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Atur tampilan dan preferensi aplikasi Catatan Kuliah.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // TAMPILAN APLIKASI
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null
                    )

                    Text(
                        text = "Tampilan Aplikasi",
                        modifier = Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "Pilih tema yang ingin digunakan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ThemeOption(
                    title = "Terang",
                    description = "Gunakan tampilan terang.",
                    icon = {
                        Icon(Icons.Default.LightMode, contentDescription = null)
                    },
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = {
                        onThemeModeChange(ThemeMode.LIGHT)
                    }
                )

                ThemeOption(
                    title = "Gelap",
                    description = "Gunakan tampilan gelap.",
                    icon = {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                    },
                    selected = themeMode == ThemeMode.DARK,
                    onClick = {
                        onThemeModeChange(ThemeMode.DARK)
                    }
                )

                ThemeOption(
                    title = "Ikuti Sistem",
                    description = "Sesuaikan dengan tema perangkat.",
                    icon = {
                        Icon(Icons.Default.Sync, contentDescription = null)
                    },
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = {
                        onThemeModeChange(ThemeMode.SYSTEM)
                    }
                )
            }
        }

        // DATA DAN BACKUP
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null
                    )

                    Text(
                        text = "Data & Backup",
                        modifier = Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "Lindungi dan pulihkan data catatan perkuliahan Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onBackupClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null
                    )

                    Text(
                        text = "Backup Catatan",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                OutlinedButton(
                    onClick = onRestoreClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = null
                    )

                    Text(
                        text = "Restore Catatan",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Text(
                    text = "Backup disimpan dalam format JSON dan dapat digunakan untuk memulihkan catatan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // TENTANG APLIKASI
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null
                )

                Column(
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    Text(
                        text = "Tentang Aplikasi",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Catatan Kuliah",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Versi 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(4.dp))
    }

    if (restoreCount > 0) {
        AlertDialog(
            onDismissRequest = onCancelRestore,
            title = {
                Text("Konfirmasi Restore")
            },
            text = {
                Text(
                    "Ditemukan $restoreCount catatan dalam file backup. " +
                            "Seluruh catatan yang sekarang tersimpan akan diganti " +
                            "dengan data dari file tersebut. Lanjutkan?"
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRestore) {
                    Text("Pulihkan")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelRestore) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ThemeOption(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        RadioButton(
            selected = selected,
            onClick = onClick
        )
    }
}


