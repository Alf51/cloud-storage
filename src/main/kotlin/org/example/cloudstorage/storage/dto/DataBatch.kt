package org.example.cloudstorage.storage.dto

data class DataBatch(
    val data: List<DataSuccessUploadedDto>,
    val isUniqueData: Boolean
)
