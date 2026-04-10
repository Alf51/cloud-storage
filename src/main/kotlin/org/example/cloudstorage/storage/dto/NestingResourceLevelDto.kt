package org.example.cloudstorage.storage.dto

import java.util.UUID

data class NestingResourceLevelDto(
    val uuid: UUID,
    val dataName: String,
    val nestingLevel: Int,
)
