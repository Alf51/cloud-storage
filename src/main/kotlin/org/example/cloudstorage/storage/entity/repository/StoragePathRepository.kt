package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.ResourceRelativePathDto
import org.example.cloudstorage.storage.dto.TrashResourcesDto
import org.example.cloudstorage.storage.dto.NestingResourceLevelDto
import java.time.Instant
import java.util.*

interface StoragePathRepository {
    fun findLastParent(objectNames: List<String>, personId: Long): NestingResourceLevelDto?
    fun findTrash(personId: Long): List<TrashResourcesDto>
    fun updateDeletedTime(uuid: UUID, personId: Long, deleteAt: Instant?): Int
    fun findAllResourceWithRelativePath(personId: Long, parentUuid: UUID, prefixPath: String): List<ResourceRelativePathDto>
}