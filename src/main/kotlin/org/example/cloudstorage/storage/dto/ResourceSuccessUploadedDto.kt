package org.example.cloudstorage.storage.dto

data class ResourceSuccessUploadedDto(
    val path: String,
    val name: String,
    val size: Long?,
    val type: StorageResourceType,
)
