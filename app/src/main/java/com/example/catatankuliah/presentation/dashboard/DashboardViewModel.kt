package com.example.catatankuliah.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> =
        _uiState.asStateFlow()

    init {
        muatDashboard()
    }

    private fun muatDashboard() {
        viewModelScope.launch {

            combine(
                container.getCatatanUseCase(),
                container.getTotalCatatanUseCase(),
                container.getKategoriUseCase()
            ) { daftar, total, kategori ->

                DashboardUiState(
                    daftarCatatan = daftar.sortedByDescending {
                        it.createdAt
                    },
                    totalCatatan = total,
                    daftarKategori = kategori,
                    sedangMemuat = false
                )

            }.catch { error ->
                _uiState.value = DashboardUiState(
                    sedangMemuat = false,
                    pesanError = error.message
                        ?: "Gagal memuat data Dashboard"
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
