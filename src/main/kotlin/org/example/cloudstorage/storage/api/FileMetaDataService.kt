package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DataUploadDto
import org.example.cloudstorage.storage.dto.DirectoryResponseDto
import org.example.cloudstorage.storage.dto.MetaDataDto
import java.util.UUID

interface FileMetaDataService {
    fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto
    fun createDirectory(path: String): DirectoryResponseDto
    fun delete(uuid: UUID)
}