package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.*

interface FileStorageFacade {
    fun uploadList(dataList: List<DataUploadDto>): List<ResourceSuccessUploadedDto>
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto>
    fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): ResourceSuccessUploadedDto
    fun markAsDelete(resourceMetaDataDto: ResourceMetaDataDto)
    fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto
}