package com.example.catatankuliah.presentation.kategori

import com.example.catatankuliah.domain.model.Catatan

data class KategoriUiState(
    val daftarKategori: List<String> = emptyList(),
    val jumlahCatatan: Map<String, Int> = emptyMap(),
    val kategoriTerpilih: String? = null,
    val daftarCatatan: List<Catatan> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
)
