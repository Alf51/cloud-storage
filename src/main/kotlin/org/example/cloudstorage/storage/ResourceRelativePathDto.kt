package org.example.cloudstorage.storage

import java.util.*

data class ResourceRelativePathDto(
    val fullName: String,
    val uuid: UUID,
    val isDir: Boolean,
)