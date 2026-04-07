package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.ResourceUploadDto

interface CloudStorageService {
    fun putInFileStorage(objectKey: String, resourceUploadDto: ResourceUploadDto)
    fun deleteResource(objectKeyList: List<String>)
    fun deleteResource(objectKey: String)
}