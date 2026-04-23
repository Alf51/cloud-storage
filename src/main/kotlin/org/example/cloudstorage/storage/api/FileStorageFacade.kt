package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DownloadResourceDto
import org.example.cloudstorage.storage.dto.*

interface FileStorageFacade {
    fun uploadList(dataList: List<ResourceUploadDto>): List<ResourceSuccessUploadedDto>
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto>
    fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): ResourceSuccessUploadedDto
    fun markAsDelete(resourceMetaDataDto: ResourceMetaDataDto)
    fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto
    fun restoreResource(moveResourceDto: ShortTrashResourcesDto)
    fun getTrash(personId: Long): List<TrashResourcesDto>
    fun deleteResource(dto: ShortTrashResourcesDto)
    fun download(dto: ResourceMetaDataDto): DownloadResourceDto
    fun search(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto>
}