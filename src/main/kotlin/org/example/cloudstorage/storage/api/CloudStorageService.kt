package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DataUploadDto

interface CloudStorageService {
    fun putInFileStorage(objectKey: String, dataUploadDto: DataUploadDto)
}