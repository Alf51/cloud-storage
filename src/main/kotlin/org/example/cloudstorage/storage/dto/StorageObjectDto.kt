package org.example.cloudstorage.storage.dto

import java.util.*

data class StorageObjectDto(
    val uuid: UUID,
    val path: String,
    val name: String,
    val size: Long?,
    val type: StorageResourceType,
)
