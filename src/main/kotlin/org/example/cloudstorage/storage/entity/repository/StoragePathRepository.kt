package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.dto.TrashResourcesDto
import org.example.cloudstorage.storage.dto.NestingResourceLevelDto
import java.time.Instant
import java.util.*

interface StoragePathRepository {
    fun findLastParent(objectNames: List<String>, personId: Long): NestingResourceLevelDto?
    fun updateDeletedTime(uuid: UUID, deleteAt: Instant?): Int
    fun findTrash(personId: Long): List<TrashResourcesDto>
}