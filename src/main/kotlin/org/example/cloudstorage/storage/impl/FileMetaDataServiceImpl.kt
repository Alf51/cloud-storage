package org.example.cloudstorage.storage.impl

import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.storage.ResourceRelativePathDto
import org.example.cloudstorage.storage.StorageObjectDto
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.storage.dto.mapper.toStorageDto
import org.example.cloudstorage.storage.dto.mapper.toSuccessDto
import org.example.cloudstorage.storage.dto.mapper.toSuccessDtoList
import org.example.cloudstorage.storage.entity.StorageObject
import org.example.cloudstorage.storage.entity.repository.StorageRepository
import org.example.cloudstorage.storage.exceptions.*
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.dao.DuplicateKeyException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class FileMetaDataServiceImpl(
    private val storageRepository: StorageRepository,
    private val personRepository: PersonRepository,
) : FileMetaDataService {

    @Transactional
    override fun uploadMetaData(resourceUploadDto: ResourceUploadDto): MetaDataDto {
        val fullPath = normalizeFullPath(resourceUploadDto.path, resourceUploadDto.dataName)
        val splitPath = splitPath(fullPath)
        validatePathSegments(splitPath)
        val nestingLevelDto = storageRepository.findLastParent(splitPath, resourceUploadDto.personId)

        val nestingLevel = nestingLevelDto?.nestingLevel ?: 0

        if (nestingLevel == splitPath.size) {
            throw DataNotUniqueException("object: ${resourceUploadDto.dataName} is already existed")
        }

        val shortResourceUploadDto =
            ShortResourceUploadDto(resourceUploadDto.personId, resourceUploadDto.size, splitPath)
        val lastUploadedObject = saveUploadedObject(shortResourceUploadDto, nestingLevelDto)
        val type =
            if (resourceUploadDto.dataName.endsWith('/')) StorageResourceType.DIRECTORY else StorageResourceType.FILE

        return MetaDataDto(lastUploadedObject.uuid, type)
    }

    @Transactional
    override fun createDirectory(path: String, personId: Long): DirectoryResponseDto {
        var normalizedPath = normalizePath(path)

        if (!normalizedPath.endsWith("/")) {
            normalizedPath += "/"
        }

        val splitPath = splitPath(normalizedPath)
        validatePathSegments(splitPath)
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
        storageRepository.deleteByUuidHard(uuid)
        log.debug("Metadata delete successful: {}", uuid)
    }

    @Transactional
    override fun getDirInfoContent(resourceMetaDataDto: ResourceMetaDataDto): List<ResourceSuccessUploadedDto> {
        val fullPath = normalizeFullPath(resourceMetaDataDto.path, "")

        if (fullPath.isEmpty() || fullPath == "/") {
            val storageObjectList = storageRepository.findAllChildren(null, resourceMetaDataDto.personId, false)
            return storageObjectList.toSuccessDtoList(fullPath)
        }

        val splitPath = splitPath(fullPath)

        val nestingLevelDto = storageRepository.findLastParent(splitPath, resourceMetaDataDto.personId)

        if (nestingLevelDto != null && nestingLevelDto.nestingLevel != splitPath.size) {
            throw DirectoryNotFoundException("directory not found in path='${resourceMetaDataDto.path}'")
        }

        val storageObjectList = storageRepository.findAllChildren(nestingLevelDto!!.uuid, resourceMetaDataDto.personId, false)
        val resultList = storageObjectList.toSuccessDtoList(fullPath)

        return resultList
    }

    @Transactional
    override fun getStorageObjectInfo(resourceMetaDataDto: ResourceMetaDataDto): StorageObjectDto {
        val nestingLevelDto = getLastParent(resourceMetaDataDto);

        val storageObject = storageRepository.findById(nestingLevelDto.uuid)
            .orElseThrow { ResourceNotFoundException("Resource not found in path='${resourceMetaDataDto.path}'") }

        return storageObject.toStorageDto(resourceMetaDataDto.path)
    }

    @Transactional
    override fun markedDeleteResource(resourceMetaDataDto: ResourceMetaDataDto) {
        val nestingLevelDto = getLastParent(resourceMetaDataDto)
        storageRepository.updateDeletedTime(nestingLevelDto.uuid, resourceMetaDataDto.personId, Instant.now())

        log.debug("Data is marked delete in path: {}", resourceMetaDataDto.path)
    }

    @Transactional
    override fun moveResource(moveResourceDto: MoveResourceDto): ResourceSuccessUploadedDto {
        val fullPathFrom = normalizeFullPath(moveResourceDto.from, "")
        val metaDataFrom = ResourceMetaDataDto(moveResourceDto.personId, fullPathFrom)
        val resourceUuid = getLastParent(metaDataFrom).uuid

        val fullPathTo = normalizeFullPath(moveResourceDto.to, "")
        val normalizePathTo = if (isDir(fullPathFrom) && !isDir(fullPathTo)) {
            fullPathTo.plus("/")
        } else if (!isDir(fullPathFrom)) {
            fullPathTo.removeSuffix("/")
        } else {
            fullPathTo
        }

        if (isDir(fullPathFrom) && fullPathTo.startsWith(fullPathFrom)) {
            throw DataNotUniqueException("Cannot move a directory into itself or its subdirectory")
        }

        val splitPathTo = splitPath(normalizePathTo)
        validatePathSegments(splitPathTo)

        val nestingLevelTo = storageRepository.findLastParent(splitPathTo, moveResourceDto.personId)

        if (nestingLevelTo != null && nestingLevelTo.nestingLevel == splitPathTo.size) {
            throw InvalidResourceNameException("Resource whit same name is already existed in path: '${moveResourceDto.to}'")
        }

        val newName = splitPathTo.last()
        val targetParentPath = splitPathTo.dropLast(1)
        val newParentDirUuid = if (splitPathTo.size > 1) {
            val shortDto = ShortResourceUploadDto(moveResourceDto.personId, 0, targetParentPath)
            saveUploadedObject(shortDto, nestingLevelTo).uuid
        } else {
            null
        }

        val updatedStorageObject = updateStorageObject(resourceUuid, newParentDirUuid, newName)
        return updatedStorageObject.toSuccessDto(targetParentPath.joinToString(""))
    }


    override fun getTrash(personId: Long): List<TrashResourcesDto> {
        return storageRepository.findTrash(personId)
    }

    @Transactional
    override fun restoreResource(moveResourceDto: ShortTrashResourcesDto) {
        runCatching {
            storageRepository.updateDeletedTime(moveResourceDto.uuid, moveResourceDto.personId, null)
        }.onFailure { exception ->
            when (exception) {
                is DuplicateKeyException -> throw DataNotUniqueException("Resource with that name already exists.")
                else -> throw exception
            }
        }
    }

    @Transactional
    override fun getAllChildrenUuid(parentUuid: UUID, personId: Long, isDeleted: Boolean): List<UUID> {
        return storageRepository.findAllChildren(parentUuid, personId, isDeleted).map { it.uuid }
    }

    @Transactional
    override fun getResource(uuid: UUID): StorageObject {
        return storageRepository.findById(uuid)
            .orElseThrow { ResourceNotFoundException("Resource not found by uuid: '$uuid'") }
    }

    @Transactional
    override fun findAllResourceWithRelativePath(parentUuid: UUID, personId: Long, prefixPath: String): List<ResourceRelativePathDto> {
        return storageRepository.findAllResourceWithRelativePath(personId, parentUuid, prefixPath)
    }

    @Transactional
    override fun searchResource(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto> {
        return storageRepository.searchResource(personId, prefixName)
    }

    @Transactional
    override fun getAllFileUuids(): Set<UUID> {
        return storageRepository.findAllUuidFiles()
    }

    @Transactional
    override fun deleteAll(uuids: List<UUID>) {
        storageRepository.deleteAllById(uuids)
    }

    private fun updateStorageObject(uuid: UUID, parentUuid: UUID?, newName: String): StorageObject {
        val originalResource = storageRepository.findById(uuid)
            .orElseThrow { ResourceNotFoundException("Resource not found by uuid: '$uuid'") }
        val parent = parentUuid?.let { storageRepository.getReferenceById(it) }
        originalResource.parent = parent
        originalResource.dataName = newName
        return storageRepository.save(originalResource)
    }

    private fun saveUploadedObject(
        shortResourceUploadDto: ShortResourceUploadDto,
        nestingResourceLevelDto: NestingResourceLevelDto?,
    ): StorageObject {
        var lastUploadedObject = nestingResourceLevelDto?.uuid?.let { storageRepository.getReferenceById(it) }
        val personRef = personRepository.getReferenceById(shortResourceUploadDto.personId)
        val splitPath = shortResourceUploadDto.splitPath
        val nestingLevel = nestingResourceLevelDto?.nestingLevel ?: 0

        val newObjects = mutableListOf<StorageObject>()
        for (i in nestingLevel until splitPath.size) {
            val currentDataName = splitPath[i]
            val parent = lastUploadedObject
            val isDir = currentDataName.endsWith("/")

            val size = if (!isDir) shortResourceUploadDto.size else 0

            //Пока null, в перспективе contentType доставать из DTO (нет нечего более постоянного, чем временное)
            val currentObject = StorageObject(personRef, parent, currentDataName, size, isDir, null)
            newObjects.add(currentObject)
            lastUploadedObject = currentObject

            if (i == splitPath.lastIndex) {
                storageRepository.saveAll(newObjects)
                log.trace("$currentDataName meta data uploaded as path '${splitPath.joinToString { "" }}'")
            }
        }

        return lastUploadedObject!!
    }

    private fun getLastParent(resourceMetaDataDto: ResourceMetaDataDto): NestingResourceLevelDto {
        val splitPath = splitPath(resourceMetaDataDto.path)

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

    private fun normalizeFullPath(path: String, dataName: String): String {
        val safePath = normalizePath(path)
        val safeName = normalizePath(dataName)

        if (safePath.isEmpty()) {
            return safeName
        }

        if (safeName.isEmpty()) {
            return safePath.removePrefix("/")
        }

        val cleanPath = safePath.removePrefix("/").removeSuffix("/")
        val cleanName = safeName.removePrefix("/")

        return "$cleanPath/$cleanName"
    }

    private fun normalizePath(path: String): String {
        return path.replace('\\', '/')
            .replace(Regex("/+"), "/")
    }

    private fun isDir(path: String): Boolean = path.endsWith("/")

    private fun validatePathSegments(parts: List<String>) {
        val forbiddenChars = Regex("[<>:\"|?*\\x00-\\x1F]")

        for (part in parts) {
            val cleanName = part.removeSuffix("/")

            if (forbiddenChars.containsMatchIn(cleanName)) {
                throw InvalidResourceNameException("Name '$cleanName'  contains invalid characters: $forbiddenChars")
            }
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(FileMetaDataServiceImpl::class.java)
    }
}