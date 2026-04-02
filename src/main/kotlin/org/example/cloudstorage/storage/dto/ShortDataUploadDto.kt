package org.example.cloudstorage.storage.dto

    data class ShortDataUploadDto(
        val personId: Long,
        val size: Long,
        val splitPath: List<String>,
    )