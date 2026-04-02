package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.*
import java.util.UUID

interface FileMetaDataService {
    fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto>
    fun delete(uuid: UUID)
    fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): ResourceSuccessUploadedDto
    fun markedDeleteResource(resourceMetaDataDto: ResourceMetaDataDto)
    fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto
}