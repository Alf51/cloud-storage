package org.example.cloudstorage.storage.dto

import java.util.*

data class ResourceRelativePathDto(
    val fullName: String,
    val uuid: UUID,
    val isDir: Boolean,
)