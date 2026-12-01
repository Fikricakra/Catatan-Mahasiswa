
package com.example.catatankuliah.data.backup

import com.example.catatankuliah.domain.model.Catatan
import org.json.JSONArray
import org.json.JSONObject

object CatatanJsonConverter {

    private const val APP_NAME = "Catatan Kuliah"
    private const val BACKUP_VERSION = 1

    fun encode(catatanList: List<Catatan>): String {
        validateCatatanList(catatanList)

        val data = JSONArray()

        catatanList.forEach { catatan ->
            val item = JSONObject().apply {
                put("id", catatan.id)
                put("judul", catatan.judul)
                put("isi", catatan.isi)
                put("kategori", catatan.kategori)
                put("createdAt", catatan.createdAt)
                put("updatedAt", catatan.updatedAt)
            }

            data.put(item)
        }

        return JSONObject().apply {
            put("app", APP_NAME)
            put("version", BACKUP_VERSION)
            put("backupAt", System.currentTimeMillis())
            put("totalCatatan", catatanList.size)
            put("catatan", data)
        }.toString(4)
    }

    fun decode(jsonString: String): List<Catatan> {
        require(jsonString.isNotBlank()) {
            "File backup kosong."
        }

        val root = JSONObject(jsonString)

        require(root.opt("app") is String) {
            "Informasi aplikasi pada file backup tidak valid."
        }

        require(root.getString("app") == APP_NAME) {
            "File bukan backup Catatan Kuliah."
        }

        val version = root.getInt("version")

        require(version == BACKUP_VERSION) {
            "Versi file backup tidak didukung."
        }

        val backupAt = root.getLong("backupAt")

        require(backupAt > 0L) {
            "Waktu backup tidak valid."
        }

        val data = root.getJSONArray("catatan")
        val totalCatatan = root.getInt("totalCatatan")

        require(totalCatatan >= 0) {
            "Jumlah catatan pada metadata tidak valid."
        }

        require(totalCatatan == data.length()) {
            "Jumlah catatan tidak sesuai dengan metadata backup."
        }

        val result = mutableListOf<Catatan>()

        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i)
                ?: throw IllegalArgumentException(
                    "Data catatan ke-${i + 1} tidak valid."
                )

            val id = getLongField(item, "id")
            val judul = getStringField(item, "judul")
            val isi = getStringField(item, "isi")
            val kategori = getStringField(item, "kategori")
            val createdAt = getLongField(item, "createdAt")
            val updatedAt = getLongField(item, "updatedAt")

            require(id > 0L && id <= Int.MAX_VALUE) {
                "ID catatan ke-${i + 1} tidak valid."
            }

            require(judul.isNotBlank()) {
                "Judul catatan ke-${i + 1} tidak boleh kosong."
            }

            require(kategori.isNotBlank()) {
                "Kategori catatan ke-${i + 1} tidak boleh kosong."
            }

            require(createdAt >= 0L && updatedAt >= 0L) {
                "Waktu catatan ke-${i + 1} tidak valid."
            }

            result.add(
                Catatan(
                    id = id.toInt(),
                    judul = judul,
                    isi = isi,
                    kategori = kategori,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            )
        }

        validateCatatanList(result)

        return result
    }

    private fun getStringField(
        json: JSONObject,
        key: String
    ): String {
        require(json.has(key) && !json.isNull(key)) {
            "Field '$key' tidak ditemukan."
        }

        val value = json.opt(key)

        require(value is String) {
            "Field '$key' harus berupa teks."
        }

        return value
    }

    private fun getLongField(
        json: JSONObject,
        key: String
    ): Long {
        require(json.has(key) && !json.isNull(key)) {
            "Field '$key' tidak ditemukan."
        }

        val value = json.opt(key)

        require(value is Number) {
            "Field '$key' harus berupa angka."
        }

        val longValue = value.toString().toLongOrNull()

        require(longValue != null) {
            "Field '$key' harus berupa bilangan bulat."
        }

        return longValue
    }

    private fun validateCatatanList(
        catatanList: List<Catatan>
    ) {
        val ids = catatanList.map { it.id }

        require(ids.all { it > 0 }) {
            "ID catatan harus lebih besar dari nol."
        }

        require(ids.distinct().size == ids.size) {
            "Terdapat ID catatan yang duplikat."
        }

        catatanList.forEachIndexed { index, catatan ->
            require(catatan.judul.isNotBlank()) {
                "Judul catatan ke-${index + 1} tidak boleh kosong."
            }

            require(catatan.kategori.isNotBlank()) {
                "Kategori catatan ke-${index + 1} tidak boleh kosong."
            }

            require(catatan.createdAt >= 0L && catatan.updatedAt >= 0L) {
                "Waktu catatan ke-${index + 1} tidak valid."
            }
        }
    }
}
