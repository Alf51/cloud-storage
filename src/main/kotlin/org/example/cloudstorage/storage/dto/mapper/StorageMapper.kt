package org.example.cloudstorage.storage.dto.mapper

import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.StorageDataType
import org.example.cloudstorage.storage.entity.StorageObject

fun StorageObject.toSuccessDto(currentPath: String) = DataSuccessUploadedDto(
    path = currentPath,
    name = this.dataName,
    size = this.size,
    type = if (this.isDir) StorageDataType.DIRECTORY else StorageDataType.FILE
)

fun List<StorageObject>.toSuccessDtoList(currentPath: String): List<DataSuccessUploadedDto> = (
    this.map { it.toSuccessDto(currentPath) }
)