package org.example.cloudstorage.storage.dto

import java.io.InputStream

data class ResourceUploadDto(
    val personId: Long,
    val path: String,
    val streamProvider: () -> InputStream,
    val dataName: String,
    val size: Long
)