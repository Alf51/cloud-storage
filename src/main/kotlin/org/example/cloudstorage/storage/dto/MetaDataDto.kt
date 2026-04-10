package org.example.cloudstorage.storage.dto

import java.util.UUID

data class MetaDataDto(
    val uuid: UUID,
    val type: StorageResourceType,
)
