package com.example.catatankuliah.presentation.kategori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.di.AppContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class KategoriViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(KategoriUiState())
    val uiState: StateFlow<KategoriUiState> = _uiState.asStateFlow()

    private var kategoriJob: Job? = null

    init {
        muatKategori()
    }

    private fun muatKategori() {
        viewModelScope.launch {
            combine(
                container.getKategoriUseCase(),
                container.getCatatanUseCase()
            ) { kategori, catatan ->

                val jumlah = kategori.associateWith { nama ->
                    catatan.count { it.kategori == nama }
                }

                kategori to jumlah
            }.collect { (kategori, jumlah) ->

                _uiState.update {
                    it.copy(
                        daftarKategori = kategori,
                        jumlahCatatan = jumlah,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    fun onEvent(event: KategoriEvent) {
        when (event) {
            is KategoriEvent.PilihKategori -> {
                pilihKategori(event.kategori)
            }

            KategoriEvent.KembaliKeDaftar -> {
                kategoriJob?.cancel()
                _uiState.update {
                    it.copy(
                        kategoriTerpilih = null,
                        daftarCatatan = emptyList()
                    )
                }
            }

            KategoriEvent.BersihkanPesan -> {
                _uiState.update {
                    it.copy(pesan = null)
                }
            }
        }
    }

    private fun pilihKategori(kategori: String) {
        kategoriJob?.cancel()

        _uiState.update {
            it.copy(
                kategoriTerpilih = kategori,
                daftarCatatan = emptyList(),
                sedangMemuat = true,
                pesan = null
            )
        }

        kategoriJob = viewModelScope.launch {
            try {
                container.getCatatanByKategoriUseCase(kategori)
                    .collect { daftar ->

                        _uiState.update {
                            it.copy(
                                daftarCatatan = daftar,
                                sedangMemuat = false
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        pesan = e.message ?: "Gagal memuat catatan kategori."
                    )
                }
            }
        }
    }
}
