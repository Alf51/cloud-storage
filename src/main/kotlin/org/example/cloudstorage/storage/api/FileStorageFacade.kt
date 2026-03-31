package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.example.cloudstorage.storage.dto.ResourceMetaDataDto
import org.example.cloudstorage.storage.dto.DirectoryResponseDto

interface FileStorageFacade {
    fun uploadList(dataList: List<DataUploadDto>): List<DataSuccessUploadedDto>
    fun createDirectory(path: String, personId: Long): DirectoryResponseDto
    fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<DataSuccessUploadedDto>
    fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): DataSuccessUploadedDto
    fun markAsDelete(resourceMetaDataDto: ResourceMetaDataDto)
}