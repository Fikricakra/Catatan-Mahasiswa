
package com.example.catatankuliah.presentation.catatan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.CatatanApplication
import com.example.catatankuliah.domain.model.Catatan

@Composable
fun CatatanScreen() {
    val context = LocalContext.current.applicationContext
            as CatatanApplication

    val factory = remember(context) {
        CatatanViewModelFactory(context.container)
    }

    val viewModel: CatatanViewModel = viewModel(
        factory = factory
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CatatanContent(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var catatanAkanDihapus by remember {
        mutableStateOf<Catatan?>(null)
    }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(CatatanEvent.BersihkanPesan)
        }
    }


    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onEvent(CatatanEvent.Tambah)
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Catatan Kuliah",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Simpan dan kelola materi perkuliahan Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Statistik
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Total Catatan",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = state.totalCatatan.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Pencarian
            OutlinedTextField(
                value = state.kataKunci,
                onValueChange = {
                    onEvent(CatatanEvent.Cari(it))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari catatan") },
                placeholder = {
                    Text("Judul, isi, atau kategori...")
                },
                singleLine = true
            )

            // Filter kategori
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.daftarKategori.forEach { kategori ->
                    FilterChip(
                        selected = state.kategoriTerpilih == kategori,
                        onClick = {
                            onEvent(
                                CatatanEvent.PilihKategori(kategori)
                            )
                        },
                        label = {
                            Text(kategori)
                        }
                    )
                }
            }

            // Daftar catatan
            Text(
                text = "Daftar Catatan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            when {
                state.sedangMemuat -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                }

                state.daftarCatatan.isEmpty() -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada catatan",
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )
                            Text(
                                text = "Tekan tombol + untuk membuat catatan baru.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    state.daftarCatatan.forEach { catatan ->
                        CatatanItem(
                            catatan = catatan,
                            onEdit = {
                                onEvent(CatatanEvent.Edit(catatan))
                            },
                            onDelete = {
                                catatanAkanDihapus = catatan
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    // Dialog tambah dan edit
    if (state.tampilkanEditor) {
        AlertDialog(
            onDismissRequest = {
                onEvent(CatatanEvent.TutupEditor)
            },
            title = {
                Text(
                    if (state.idSedangDiedit == null) {
                        "Tambah Catatan"
                    } else {
                        "Edit Catatan"
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.judulInput,
                        onValueChange = {
                            onEvent(CatatanEvent.JudulBerubah(it))
                        },
                        label = { Text("Judul") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = state.isiInput,
                        onValueChange = {
                            onEvent(CatatanEvent.IsiBerubah(it))
                        },
                        label = { Text("Isi catatan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = state.kategoriInput,
                        onValueChange = {
                            onEvent(CatatanEvent.KategoriBerubah(it))
                        },
                        label = { Text("Kategori") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEvent(CatatanEvent.Simpan)
                    },
                    enabled = !state.sedangMenyimpan
                ) {
                    if (state.sedangMenyimpan) {
                        CircularProgressIndicator()
                    } else {
                        Text("Simpan")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onEvent(CatatanEvent.TutupEditor)
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog konfirmasi hapus
    catatanAkanDihapus?.let { catatan ->
        AlertDialog(
            onDismissRequest = {
                catatanAkanDihapus = null
            },
            title = {
                Text("Hapus Catatan?")
            },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus \"${catatan.judul}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(CatatanEvent.Hapus(catatan))
                        catatanAkanDihapus = null
                    }
                ) {
                    Text(
                        "Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        catatanAkanDihapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun CatatanItem(
    catatan: Catatan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = catatan.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = catatan.kategori,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (catatan.isi.isNotBlank()) {
                Text(
                    text = catatan.isi,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }

                TextButton(onClick = onDelete) {
                    Text(
                        "Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
