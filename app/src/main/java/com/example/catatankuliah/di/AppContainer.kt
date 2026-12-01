
package com.example.catatankuliah.di

import android.content.Context
import com.example.catatankuliah.data.local.CatatanDatabase
import com.example.catatankuliah.data.repository.CatatanRepositoryImpl
import com.example.catatankuliah.domain.repository.CatatanRepository
import com.example.catatankuliah.domain.usecase.*
import com.example.catatankuliah.domain.usecase.BackupCatatanUseCase
import com.example.catatankuliah.domain.usecase.RestoreCatatanUseCase

class AppContainer(context: Context) {

    // Database
    private val database = CatatanDatabase.getDatabase(context)

    // Repository
    val catatanRepository: CatatanRepository =
        CatatanRepositoryImpl(database.catatanDao())

    // Use Cases
    val getCatatanUseCase =
        GetCatatanUseCase(catatanRepository)

    val saveCatatanUseCase =
        SaveCatatanUseCase(catatanRepository)

    val deleteCatatanUseCase =
        DeleteCatatanUseCase(catatanRepository)

    val searchCatatanUseCase =
        SearchCatatanUseCase(catatanRepository)

    val getTotalCatatanUseCase =
        GetTotalCatatanUseCase(catatanRepository)

    val getKategoriUseCase =
        GetKategoriUseCase(catatanRepository)

    val getCatatanByKategoriUseCase =
        GetCatatanByKategoriUseCase(catatanRepository)

    val getCatatanByIdUseCase =
        GetCatatanByIdUseCase(catatanRepository)

    val backupCatatanUseCase =
        BackupCatatanUseCase(catatanRepository)

    val restoreCatatanUseCase =
        RestoreCatatanUseCase(catatanRepository)

}
