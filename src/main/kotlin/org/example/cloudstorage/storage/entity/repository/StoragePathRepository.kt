package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.dto.ResourceRelativePathDto
import org.example.cloudstorage.storage.dto.TrashResourcesDto
import org.example.cloudstorage.storage.dto.NestingResourceLevelDto
import org.example.cloudstorage.storage.dto.ResourceSuccessUploadedDto
import java.time.Instant
import java.util.*

interface StoragePathRepository {
    fun findLastParent(objectNames: List<String>, personId: Long): NestingResourceLevelDto?
    fun findTrash(personId: Long): List<TrashResourcesDto>
    fun updateDeletedTime(uuid: UUID, personId: Long, deleteAt: Instant?): Int
    fun findAllResourceWithRelativePath(personId: Long, parentUuid: UUID, prefixPath: String): List<ResourceRelativePathDto>
    fun searchResource(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto>
}