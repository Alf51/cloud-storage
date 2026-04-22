package org.example.cloudstorage.storage.jobs

import jakarta.transaction.Transactional
import org.example.cloudstorage.storage.api.CloudStorageService
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service

@Service
@EnableScheduling
class MetaDataCleaner(
    private val fileMetaDataService: FileMetaDataService,
    private val cloudStorageService: CloudStorageService
) {

    @Scheduled(cron = "0 0 2 * * *", zone = "Europe/Moscow")
    @Transactional
    //переделать на механиз партиций
    fun deleteFilesWithDeadLinks() {
        val storageUuids = cloudStorageService.getUuids()
        val metaDataUuids = fileMetaDataService.getAllFileUuids()
        val ghostFiles = metaDataUuids.minus(storageUuids).toList()
        fileMetaDataService.deleteAll(ghostFiles)

    }
}