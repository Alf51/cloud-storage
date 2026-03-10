package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.example.cloudstorage.storage.dto.DirectoryResponseDto

interface FileStorageFacade {
    fun uploadList(dataList: List<DataUploadDto>): List<DataSuccessUploadedDto>
    fun createDirectory(path: String): DirectoryResponseDto
}