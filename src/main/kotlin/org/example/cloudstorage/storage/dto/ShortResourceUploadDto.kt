package org.example.cloudstorage.storage.dto

    data class ShortResourceUploadDto(
        val personId: Long,
        val size: Long,
        val splitPath: List<String>,
    )