package org.example.cloudstorage.storage.impl

import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.dto.mapper.toSuccessDto
import org.example.cloudstorage.storage.dto.mapper.toSuccessDtoList
import org.example.cloudstorage.storage.entity.StorageObject
import org.example.cloudstorage.storage.entity.repository.StorageRepository
import org.example.cloudstorage.storage.exceptions.DataNotUniqueException
import org.example.cloudstorage.storage.exceptions.DirectoryNotFoundException
import org.example.cloudstorage.storage.exceptions.ParentNotExistedException
import org.example.cloudstorage.storage.exceptions.ResourceNotFoundException
import org.example.cloudstorage.usecases.services.PersonService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class FileMetaDataServiceImpl(
    private val personService: PersonService,
    private val storageRepository: StorageRepository,
    private val personRepository: PersonRepository,
) : FileMetaDataService {

    @Transactional
    override fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto {
        val fullPath = getFullPath(dataUploadDto.path, dataUploadDto.dataName)
        val splitPath = splitPath(fullPath)
        val nestingLevelDto = storageRepository.findLastParent(splitPath, dataUploadDto.personId)

        val nestingLevel = nestingLevelDto?.nestingLevel ?: 0

        if (nestingLevel == splitPath.size) {
            throw DataNotUniqueException("object: ${dataUploadDto.dataName} is already existed")
        }

        var lastUploadedObject = nestingLevelDto?.uuid?.let { storageRepository.getReferenceById(it) }
        val personRef = personRepository.getReferenceById(dataUploadDto.personId)

        for (i in nestingLevel until splitPath.size) {
            val currentDataName = splitPath[i]
            val parent = lastUploadedObject
            val isDir = currentDataName.endsWith("/")

            val size = if (!isDir) dataUploadDto.size else 0

            //todo contentType доставать из DTO
            val storageObject = StorageObject(personRef, parent, currentDataName, size, isDir, null)
            val currentObject = storageRepository.save(storageObject)
            lastUploadedObject = storageRepository.getReferenceById(currentObject.uuid)

            if (i == splitPath.lastIndex) {
                log.trace("$currentDataName meta data uploaded as path '${dataUploadDto.path}'")
            }
        }

        val type = if (dataUploadDto.dataName.endsWith('/')) StorageDataType.DIRECTORY else StorageDataType.FILE

        return MetaDataDto(lastUploadedObject!!.uuid, type)
    }

    @Transactional
    override fun createDirectory(path: String, personId: Long): DirectoryResponseDto {
        var normalizedPath = normalizePath(path)

        if (!normalizedPath.endsWith("/")) {
            normalizedPath += "/"
        }

        val splitPath = splitPath(normalizedPath)
        val nestingLevelDto = storageRepository.findLastParent(splitPath, personId)
        val nestingLevel = nestingLevelDto?.nestingLevel ?: 0

        if (splitPath.size == nestingLevel) {
            throw DataNotUniqueException("Directory: '$path' is already existed")
        }

        if (splitPath.size - nestingLevel > 1) {
            throw ParentNotExistedException("Parent directory in path: `$path` not exist")
        }

        val person = personRepository.getReferenceById(personId)
        val parent = if (nestingLevelDto?.uuid != null) {
            storageRepository.getReferenceById(nestingLevelDto.uuid)
        } else {
            null
        }

        val dirName = splitPath.last()

        val storageObject = StorageObject(person, parent, splitPath.last(), 0, isDir = true, null)
        storageRepository.save(storageObject)

        var lastParentDir = splitPath.dropLast(1).joinToString("")
        lastParentDir = lastParentDir.ifEmpty { "/" }

        val dirNameWithoutSuffix = dirName.removeSuffix("/")

        return DirectoryResponseDto(lastParentDir, dirNameWithoutSuffix)
    }

    @Transactional
    override fun delete(uuid: UUID) {
        storageRepository.deleteById(uuid)
        log.debug("Metadata delete successful: {}", uuid)
    }

    private fun getFullPath(path: String, dataName: String): String {
        val safePath = normalizePath(path)
        val safeName = normalizePath(dataName)

        if (safePath.isEmpty()) {
            return safeName
        }

        val cleanPath = safePath.removePrefix("/").removeSuffix("/")
        val cleanName = safeName.removePrefix("/")

        return "$cleanPath/$cleanName"
    }

    private fun normalizePath(path: String): String {
        return path.replace('\\', '/')
            .replace(Regex("/+"), "/")
    }

    @Transactional
    override fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<DataSuccessUploadedDto> {
        val fullPath = getFullPath(resourceMetaDataDto.path, "")

        if (fullPath.isEmpty() || fullPath == "/") {
            val storageObjectList = storageRepository.findAllChildren(null, resourceMetaDataDto.personId)
            return storageObjectList.toSuccessDtoList(fullPath)
        }

        val splitPath = splitPath(fullPath)

        //todo это же два запроса в БД будет.. мб я всё могу за один запрос сделать ?
        val nestingLevelDto = storageRepository.findLastParent(splitPath, resourceMetaDataDto.personId)

        if (nestingLevelDto != null && nestingLevelDto.nestingLevel != splitPath.size) {
            throw DirectoryNotFoundException("directory not found in path='${resourceMetaDataDto.path}'")
        }

        val storageObjectList = storageRepository.findAllChildren(nestingLevelDto!!.uuid, resourceMetaDataDto.personId)
        val resultList = storageObjectList.toSuccessDtoList(fullPath)

        return resultList
    }

    @Transactional
    override fun getResourceInfo(resourceMetaDataDto: ResourceMetaDataDto): DataSuccessUploadedDto {
        val nestingLevelDto = getLastParent(resourceMetaDataDto);

        val storageObject = storageRepository.findById(nestingLevelDto.uuid)
            .orElseThrow { ResourceNotFoundException("Resource not found in path='${resourceMetaDataDto.path}'") }

        return storageObject.toSuccessDto(resourceMetaDataDto.path)
    }

    @Transactional
    override fun markedDeleteResource(resourceMetaDataDto: ResourceMetaDataDto) {
        val nestingLevelDto = getLastParent(resourceMetaDataDto)
        storageRepository.markAsDeleted(nestingLevelDto.uuid, Instant.now())

        log.debug("Data is marked delete in path: {}", resourceMetaDataDto.path)
    }

    private fun getLastParent(resourceMetaDataDto: ResourceMetaDataDto): NestingLevelDto {
        val fullPath = resourceMetaDataDto.path
        val splitPath = splitPath(fullPath)

        val nestingLevelDto = storageRepository.findLastParent(splitPath, resourceMetaDataDto.personId)

        if (nestingLevelDto == null || nestingLevelDto.nestingLevel != splitPath.size) {
            throw ResourceNotFoundException("Resource not found in path='${resourceMetaDataDto.path}'")
        }

        return nestingLevelDto
    }

    private fun splitPath(fullDataName: String): List<String> {
        val isDir: Boolean = fullDataName.endsWith('/')
        val parts = fullDataName.split('/').filter { it.isNotEmpty() }

        return parts.mapIndexed { index, name ->
            if (index != parts.lastIndex || isDir) "$name/" else name
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(FileMetaDataServiceImpl::class.java)
    }
}