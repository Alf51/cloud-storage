package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.*
import java.util.UUID

interface FileMetaDataService {
    fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto
    fun createDirectory(path: String): DirectoryResponseDto
    fun getDirInfoContent(directoryMetaDataDto: DirectoryMetaDataDto): List<DataSuccessUploadedDto>
    fun delete(uuid: UUID)
    fun getResourceInfo(directoryMetaDataDto: DirectoryMetaDataDto): DataSuccessUploadedDto
}