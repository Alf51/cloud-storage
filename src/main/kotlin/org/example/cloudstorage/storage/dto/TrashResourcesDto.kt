package org.example.cloudstorage.storage.dto

import java.time.Instant
import java.util.*

class TrashResourcesDto(
    val uuid: UUID,
    val dataName: String,
    val deleteAt: Instant,
    val type: StorageResourceType,
    val size: Long,
)