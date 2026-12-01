
package com.example.catatankuliah.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan")
data class CatatanEntity(

        @PrimaryKey(autoGenerate = true)
        val id: Int = 0,

        val judul: String,

        val isi: String,

        val kategori: String = "Umum",

        val createdAt: Long = System.currentTimeMillis(),

        val updatedAt: Long = System.currentTimeMillis()
)
