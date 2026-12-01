
package com.example.catatankuliah.presentation.catatan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.di.AppContainer
import com.example.catatankuliah.domain.model.Catatan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private val kataKunci = MutableStateFlow("")
    private val kategoriTerpilih = MutableStateFlow("Semua")

    init {
        observeCatatan()
        observeKategori()
        observeTotalCatatan()
    }

    // Mengamati catatan dan menerapkan pencarian serta filter kategori
    private fun observeCatatan() {
        viewModelScope.launch {
            combine(
                container.getCatatanUseCase(),
                kataKunci,
                kategoriTerpilih
            ) { daftar, keyword, kategori ->

                daftar.filter { catatan ->
                    val cocokKeyword =
                        catatan.judul.contains(keyword, ignoreCase = true) ||
                                catatan.isi.contains(keyword, ignoreCase = true) ||
                                catatan.kategori.contains(keyword, ignoreCase = true)

                    val cocokKategori =
                        kategori == "Semua" ||
                                catatan.kategori == kategori

                    cocokKeyword && cocokKategori
                }

            }.collect { hasil ->

                _uiState.update {
                    it.copy(
                        daftarCatatan = hasil,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    // Mengamati kategori yang tersedia
    private fun observeKategori() {
        viewModelScope.launch {
            container.getKategoriUseCase().collect { kategori ->
                _uiState.update {
                    it.copy(
                        daftarKategori = listOf("Semua") + kategori
                    )
                }
            }
        }
    }

    // Penerima seluruh event dari UI
    fun onEvent(event: CatatanEvent) {
        when (event) {

            is CatatanEvent.Cari -> {
                kataKunci.value = event.keyword
                _uiState.update {
                    it.copy(kataKunci = event.keyword)
                }
            }

            is CatatanEvent.PilihKategori -> {
                kategoriTerpilih.value = event.kategori
                _uiState.update {
                    it.copy(kategoriTerpilih = event.kategori)
                }
            }

            is CatatanEvent.JudulBerubah -> {
                _uiState.update {
                    it.copy(judulInput = event.nilai, pesan = null)
                }
            }

            is CatatanEvent.IsiBerubah -> {
                _uiState.update {
                    it.copy(isiInput = event.nilai, pesan = null)
                }
            }

            is CatatanEvent.KategoriBerubah -> {
                _uiState.update {
                    it.copy(kategoriInput = event.nilai)
                }
            }

            CatatanEvent.Tambah -> {
                _uiState.update {
                    it.copy(
                        judulInput = "",
                        isiInput = "",
                        kategoriInput = "Umum",
                        idSedangDiedit = null,
                        tampilkanEditor = true,
                        pesan = null
                    )
                }
            }

            is CatatanEvent.Edit -> {
                _uiState.update {
                    it.copy(
                        judulInput = event.catatan.judul,
                        isiInput = event.catatan.isi,
                        kategoriInput = event.catatan.kategori,
                        idSedangDiedit = event.catatan.id,
                        tampilkanEditor = true,
                        pesan = null
                    )
                }
            }

            CatatanEvent.Simpan -> simpanCatatan()

            is CatatanEvent.Hapus -> hapusCatatan(event.catatan)

            CatatanEvent.TutupEditor -> {
                _uiState.update {
                    it.copy(
                        tampilkanEditor = false,
                        idSedangDiedit = null,
                        pesan = null
                    )
                }
            }

            CatatanEvent.BersihkanPesan -> {
                _uiState.update {
                    it.copy(pesan = null)
                }
            }
        }
    }

    // Menyimpan atau memperbarui catatan
    private fun simpanCatatan() {
        val state = _uiState.value

        if (state.judulInput.isBlank()) {
            _uiState.update {
                it.copy(pesan = "Judul catatan tidak boleh kosong")
            }
            return
        }

        if (state.sedangMenyimpan) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMenyimpan = true, pesan = null)
            }

            try {
                val id = state.idSedangDiedit ?: 0

                // Mempertahankan waktu pembuatan ketika mengedit
                val catatanLama = if (id != 0) {
                    container.getCatatanByIdUseCase(id)
                } else {
                    null
                }

                val catatan = Catatan(
                    id = id,
                    judul = state.judulInput.trim(),
                    isi = state.isiInput.trim(),
                    kategori = state.kategoriInput.trim()
                        .ifBlank { "Umum" },
                    createdAt = catatanLama?.createdAt
                        ?: System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                container.saveCatatanUseCase(catatan)

                _uiState.update {
                    it.copy(
                        judulInput = "",
                        isiInput = "",
                        kategoriInput = "Umum",
                        idSedangDiedit = null,
                        tampilkanEditor = false,
                        sedangMenyimpan = false,
                        pesan = "Catatan berhasil disimpan"
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        pesan = e.message ?: "Gagal menyimpan catatan"
                    )
                }
            }
        }
    }

    // Menghapus catatan
    private fun hapusCatatan(catatan: Catatan) {
        viewModelScope.launch {
            try {
                container.deleteCatatanUseCase(catatan)

                _uiState.update {
                    it.copy(pesan = "Catatan berhasil dihapus")
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        pesan = e.message ?: "Gagal menghapus catatan"
                    )
                }
            }
        }
    }

    private fun observeTotalCatatan() {
        viewModelScope.launch {
            container.getTotalCatatanUseCase().collect { total ->
                _uiState.update {
                    it.copy(totalCatatan = total)
                }
            }
        }
    }
}
