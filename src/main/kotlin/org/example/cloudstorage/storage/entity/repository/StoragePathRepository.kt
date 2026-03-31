package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.dto.NestingLevelDto
import java.time.Instant
import java.util.*

interface StoragePathRepository {
    fun findLastParent(objectNames: List<String>, personId: Long): NestingLevelDto?
    fun markAsDeleted(uuid: UUID, deleteAt: Instant): Int
}