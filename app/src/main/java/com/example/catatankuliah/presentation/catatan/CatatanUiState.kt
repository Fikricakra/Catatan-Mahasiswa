
package com.example.catatankuliah.presentation.catatan

import com.example.catatankuliah.domain.model.Catatan

data class CatatanUiState(

    val daftarCatatan: List<Catatan> = emptyList(),

    val totalCatatan: Int = 0,

    val daftarKategori: List<String> = emptyList(),

    val kataKunci: String = "",

    val kategoriTerpilih: String = "Semua",

    val judulInput: String = "",

    val isiInput: String = "",

    val kategoriInput: String = "Umum",

    val idSedangDiedit: Int? = null,

    val sedangMemuat: Boolean = true,

    val sedangMenyimpan: Boolean = false,

    val pesan: String? = null,

    val tampilkanEditor: Boolean = false
)
