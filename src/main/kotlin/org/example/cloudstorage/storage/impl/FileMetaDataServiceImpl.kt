package org.example.cloudstorage.storage.impl

import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.entity.StorageObject
import org.example.cloudstorage.storage.entity.repository.StorageRepository
import org.example.cloudstorage.storage.exceptions.DataNotUniqueException
import org.example.cloudstorage.storage.exceptions.ParentNotExistedException
import org.example.cloudstorage.usecases.services.PersonService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class FileMetaDataServiceImpl(
    private val personService: PersonService,
    private val storageRepository: StorageRepository,
    private val personRepository: PersonRepository,
) : FileMetaDataService {

    @Transactional
    override fun uploadMetaData(dataUploadDto: DataUploadDto): MetaDataDto {
        val fullPath = getFullPath(dataUploadDto)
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
    override fun createDirectory(path: String): DirectoryResponseDto {
        val personId = personService.getCurrentUserId()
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

    private fun getFullPath(dataUploadDto: DataUploadDto): String {
        val safePath = normalizePath(dataUploadDto.path)
        val safeName = normalizePath(dataUploadDto.dataName)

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