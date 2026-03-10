package org.example.cloudstorage.storage.dto

import java.util.UUID

data class NestingLevelDto(
    val uuid: UUID,
    val dataName: String,
    val nestingLevel: Int,
)
