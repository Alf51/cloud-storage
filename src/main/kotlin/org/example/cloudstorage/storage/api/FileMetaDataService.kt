package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.ResourceRelativePathDto
import org.example.cloudstorage.storage.dto.StorageObjectDto
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.entity.StorageObject
import java.util.UUID

interface FileMetaDataService {
    fun uploadMetaData(resourceUploadDto: ResourceUploadDto): MetaDataDto
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto>
    fun delete(uuid: UUID)
    fun getStorageObjectInfo(resourceMetaDataDto: ResourceMetaDataDto): StorageObjectDto
    fun markedDeleteResource(resourceMetaDataDto: ResourceMetaDataDto)
    fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto
    fun restoreResource(moveResourceDto: ShortTrashResourcesDto)
    fun getTrash(personId: Long): List<TrashResourcesDto>
    fun getResource(uuid: UUID): StorageObject
    fun getAllChildrenUuid(parentUuid: UUID, personId: Long, isDeleted: Boolean): List<UUID>
    fun findAllResourceWithRelativePath(parentUuid: UUID, personId: Long, prefixPath: String): List<ResourceRelativePathDto>
    fun searchResource(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto>
    fun getAllFileUuids(): Set<UUID>
    fun deleteAll(uuids: List<UUID>)
}