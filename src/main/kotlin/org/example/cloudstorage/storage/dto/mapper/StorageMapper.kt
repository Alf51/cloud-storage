package org.example.cloudstorage.storage.dto.mapper

import org.example.cloudstorage.storage.dto.StorageObjectDto
import org.example.cloudstorage.storage.dto.ResourceSuccessUploadedDto
import org.example.cloudstorage.storage.dto.StorageResourceType
import org.example.cloudstorage.storage.entity.StorageObject

fun StorageObject.toSuccessDto(currentPath: String) = ResourceSuccessUploadedDto(
    path = currentPath,
    name = this.dataName,
    size = this.size,
    type = if (this.isDir) StorageResourceType.DIRECTORY else StorageResourceType.FILE
)

fun StorageObject.toStorageDto(currentPath: String) = StorageObjectDto(
    path = currentPath,
    uuid = this.uuid,
    name = this.dataName,
    size = this.size,
    type = if (this.isDir) StorageResourceType.DIRECTORY else StorageResourceType.FILE
)

fun StorageObjectDto.toSuccessDto() = ResourceSuccessUploadedDto(
    path = this.path,
    name = this.name,
    size = this.size,
    type = this.type
)


fun List<StorageObject>.toSuccessDtoList(currentPath: String): List<ResourceSuccessUploadedDto> = (
    this.map { it.toSuccessDto(currentPath) }
)