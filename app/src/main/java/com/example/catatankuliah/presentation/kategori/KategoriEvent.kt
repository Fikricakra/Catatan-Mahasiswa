package com.example.catatankuliah.presentation.kategori

sealed interface KategoriEvent {
    data class PilihKategori(val kategori: String) : KategoriEvent
    data object KembaliKeDaftar : KategoriEvent
    data object BersihkanPesan : KategoriEvent
}
