package org.example.cloudstorage.storage.impl

import io.minio.errors.MinioException
import org.example.cloudstorage.storage.DownloadResourceDto
import org.example.cloudstorage.storage.api.CloudStorageService
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.dto.mapper.toSuccessDto
import org.example.cloudstorage.storage.exceptions.DataNotUniqueException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream


@Service
class FileStorageFacadeImpl(
    private val fileMetaDataService: FileMetaDataService,
    private val cloudStorageService: CloudStorageService,
) : FileStorageFacade {

    override fun uploadList(dataList: List<ResourceUploadDto>): List<ResourceSuccessUploadedDto> {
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
        val storageDto = fileMetaDataService.getStorageObjectInfo(resourceMetaDataDto)
        return storageDto.toSuccessDto()
    }

    //todo создать крон метод, который будет отлавливать мёртвые объекты в хранилище
    private fun upload(resourceUploadDto: ResourceUploadDto): ResourceSuccessUploadedDto {
        val metaDataDto = fileMetaDataService.uploadMetaData(resourceUploadDto)

        if (metaDataDto.type == StorageResourceType.FILE) {
            val userRootKey = "user-${resourceUploadDto.personId}-files/"
            val objectKey = userRootKey + metaDataDto.uuid

            runCatching {
                cloudStorageService.putInFileStorage(objectKey, resourceUploadDto)
            }.onFailure { exception ->
                log.warn("Storage failed in upload : ${exception.message}")
                fileMetaDataService.delete(metaDataDto.uuid)
                throw exception
            }
        }

        log.debug("${resourceUploadDto.dataName} is success uploaded as path '${resourceUploadDto.path}'")

        return ResourceSuccessUploadedDto(
            resourceUploadDto.path,
            resourceUploadDto.dataName,
            resourceUploadDto.size,
            metaDataDto.type
        )
    }

    //todo создать крону в будущем при рефакторинге, которая проверит нет ли мусора раз в день
    override fun deleteResource(dto: ShortTrashResourcesDto) {
        val userPrefixKey = getUserPrefixKey(dto.personId)
        val isDir = fileMetaDataService.getResource(dto.uuid).isDir
        val objectKey = userPrefixKey + dto.uuid.toString()

        if (isDir) {
            val childUuidList = fileMetaDataService.getAllChildrenUuid(dto.uuid, dto.personId, isDeleted = true)
            val objectKeyList = childUuidList.map { userPrefixKey + it.toString() }.toMutableList()
            cloudStorageService.deleteResource(objectKeyList)
        } else {
            cloudStorageService.deleteResource(objectKey)
        }

        fileMetaDataService.delete(dto.uuid)
    }

    override fun download(dto: ResourceMetaDataDto): DownloadResourceDto {
        val storageDto = fileMetaDataService.getStorageObjectInfo(dto)
        val isDir = storageDto.type == StorageResourceType.DIRECTORY

        if (isDir) {
            val zipName = "${storageDto.name.removeSuffix("/")}.zip"
            val filesWithPathList =
                fileMetaDataService.findAllResourceWithRelativePath(storageDto.uuid, dto.personId, dto.path)
            val streamBody = StreamingResponseBody { responseOut ->
                ZipOutputStream(responseOut).use { zipOutStream ->
                    for (fileRelativePathDto in filesWithPathList) {
                        val zipEntry = ZipEntry(fileRelativePathDto.fullName)
                        zipOutStream.putNextEntry(zipEntry)

                        if (!fileRelativePathDto.isDir) {
                            val currentKey = getUserPrefixKey(dto.personId) + fileRelativePathDto.uuid
                            cloudStorageService.getStream(currentKey).use { it.copyTo(zipOutStream) }
                        }

                        zipOutStream.closeEntry()
                    }
                }
            }
            return DownloadResourceDto(streamBody, zipName, MediaType.valueOf("application/zip"))
        } else {
            val fileName = storageDto.name
            val streamBody = StreamingResponseBody { responseOut ->
                val key = getUserPrefixKey(dto.personId) + storageDto.uuid
                cloudStorageService.getStream(key).use { it.transferTo(responseOut) }
                responseOut.close()
            }
            return DownloadResourceDto(streamBody, fileName, MediaType.APPLICATION_OCTET_STREAM)
        }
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

    override fun restoreResource(moveResourceDto: ShortTrashResourcesDto) {
        fileMetaDataService.restoreResource(moveResourceDto)
    }

    override fun getTrash(personId: Long): List<TrashResourcesDto> {
        return fileMetaDataService.getTrash(personId)
    }

    override fun search(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto> {
        return fileMetaDataService.searchResource(personId, prefixName)
    }

    private fun getUserPrefixKey(personId: Long) = "user-$personId-files/"

    companion object {
        val log: Logger = LoggerFactory.getLogger(FileStorageFacadeImpl::class.java)
    }
}

