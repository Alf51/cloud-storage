package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.*
import java.util.UUID

interface FileMetaDataService {
    fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<DataSuccessUploadedDto>
    fun delete(uuid: UUID)
    fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): DataSuccessUploadedDto
    fun markedDeleteResource(resourceMetaDataDto: ResourceMetaDataDto)
}