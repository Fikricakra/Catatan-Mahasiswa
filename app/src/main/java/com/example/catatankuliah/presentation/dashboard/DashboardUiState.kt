package com.example.catatankuliah.presentation.dashboard

import com.example.catatankuliah.domain.model.Catatan

data class DashboardUiState(
    val daftarCatatan: List<Catatan> = emptyList(),
    val totalCatatan: Int = 0,
    val daftarKategori: List<String> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
)
