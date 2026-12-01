
package com.example.catatankuliah.presentation.catatan

import com.example.catatankuliah.domain.model.Catatan

sealed interface CatatanEvent {

    data class Cari(
        val keyword: String
    ) : CatatanEvent

    data class PilihKategori(
        val kategori: String
    ) : CatatanEvent

    data class JudulBerubah(
        val nilai: String
    ) : CatatanEvent

    data class IsiBerubah(
        val nilai: String
    ) : CatatanEvent

    data class KategoriBerubah(
        val nilai: String
    ) : CatatanEvent

    data object Tambah : CatatanEvent

    data class Edit(
        val catatan: Catatan
    ) : CatatanEvent

    data object Simpan : CatatanEvent

    data class Hapus(
        val catatan: Catatan
    ) : CatatanEvent

    data object TutupEditor : CatatanEvent

    data object BersihkanPesan : CatatanEvent
}
