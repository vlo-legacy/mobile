package com.f19.call.db_auto.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.f19.call.db_auto.importer.SpamListImporter
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.user.CheckTokenUseCase
import com.f19.local.repository.UserSettingLocalRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpamImportWorkerFactory @Inject constructor(
    private val getSpamListUseCase: GetSpamListUseCase,
    private val getServerPublicKeyUseCase: GetServerPublicKeyUseCase,
    private val spamListImporter: SpamListImporter,
    private val checkTokenUseCase: CheckTokenUseCase,
    private val userSettingRepository: UserSettingLocalRepository
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            SpamImportWorker::class.java.name -> {
                val worker = SpamImportWorker(appContext, workerParameters)
                worker.setDependencies(
                    getSpamListUseCase,
                    getServerPublicKeyUseCase,
                    spamListImporter
                )
                worker
            }
            else -> null
        }
    }
}