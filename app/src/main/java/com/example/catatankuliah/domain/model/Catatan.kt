package com.example.catatankuliah.domain.model

data class Catatan(
    val id: Int = 0,
    val judul: String,
    val isi: String,
    val kategori: String = "Umum",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)