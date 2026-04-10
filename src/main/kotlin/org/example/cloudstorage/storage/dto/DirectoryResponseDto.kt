package org.example.cloudstorage.storage.dto

data class DirectoryResponseDto(
    val path: String,
    val name: String,
    val type: StorageResourceType = StorageResourceType.DIRECTORY
)