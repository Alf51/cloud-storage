package org.example.cloudstorage.storage.impl

import io.minio.errors.MinioException
import org.example.cloudstorage.storage.api.CloudStorageService
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.exceptions.DataNotUniqueException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class FileStorageFacadeImpl(
    private val fileMetaDataService: FileMetaDataService,
    private val cloudStorageService: CloudStorageService,
) : FileStorageFacade {

    override fun uploadList(dataList: List<DataUploadDto>): List<ResourceSuccessUploadedDto> {
        val successList = mutableListOf<ResourceSuccessUploadedDto>()

        dataList.forEach {
            runCatching {
                successList.add(upload(it))
            }.onFailure { exception ->
                when (exception) {
                    is DataNotUniqueException, is MinioException -> log.warn(
                        "Failed upload: dataName='{}', personId='{}'",
                        it.dataName,
                        it.personId
                    )

                    else -> throw exception
                }
            }
        }

        log.info("Successfully uploaded ${successList.size} files out of ${dataList.size}")
        return successList
    }

    override fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto> {
        return fileMetaDataService.getDirInfoContent(resourceMetaDataDto)
    }

    override fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): ResourceSuccessUploadedDto {
        return fileMetaDataService.getResourceInfo(resourceMetaDataDto)
    }

    //todo создать крон метод, который будет отлавливать мёртвые объекты в хранилище
    private fun upload(dataUploadDto: DataUploadDto): ResourceSuccessUploadedDto {
        val metaDataDto = fileMetaDataService.uploadMetaData(dataUploadDto)

        if (metaDataDto.type == StorageDataType.FILE) {
            val userRootKey = "user-${dataUploadDto.personId}-files/"
            val objectKey = userRootKey + metaDataDto.uuid

            runCatching {
                cloudStorageService.putInFileStorage(objectKey, dataUploadDto)
            }.onFailure { exception ->
                log.warn("Storage failed in upload : ${exception.message}")
                fileMetaDataService.delete(metaDataDto.uuid)
                throw exception
            }
        }

        log.debug("${dataUploadDto.dataName} is success uploaded as path '${dataUploadDto.path}'")

        return ResourceSuccessUploadedDto(dataUploadDto.path, dataUploadDto.dataName, dataUploadDto.size, metaDataDto.type)
    }

    override fun createDirectory(path: String, personId: Long): DirectoryResponseDto {
        return fileMetaDataService.createDirectory(path, personId)
    }

    override fun markAsDelete(resourceMetaDataDto: ResourceMetaDataDto) {
        fileMetaDataService.markedDeleteResource(resourceMetaDataDto)
    }

    override fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto {
        return fileMetaDataService.moveResource(moveResourceDto)
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(FileStorageFacadeImpl::class.java)
    }
}

