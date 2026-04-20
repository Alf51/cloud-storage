package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.ResourceUploadDto
import java.io.InputStream
import java.util.*

interface CloudStorageService {
    fun putInFileStorage(objectKey: String, resourceUploadDto: ResourceUploadDto)
    fun deleteResource(objectKeyList: List<String>)
    fun deleteResource(objectKey: String)
    fun getStream(objectKey: String): InputStream
    fun getUuids(): Set<UUID>
}