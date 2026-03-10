package org.example.cloudstorage.storage.dto

import java.io.InputStream

data class DataUploadDto(
    val path: String,
    val inputStream: InputStream,
    val dataName: String,
    val size: Long
)