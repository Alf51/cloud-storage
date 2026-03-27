package org.example.cloudstorage.api.controllers

import jakarta.validation.constraints.NotBlank
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.example.cloudstorage.storage.dto.DirectoryMetaDataDto
import org.example.cloudstorage.storage.dto.DirectoryResponseDto
import org.example.cloudstorage.usecases.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
class StorageController(
    private val fileStorageFacade: FileStorageFacade,
    private val personService: PersonService,
) {

    @PostMapping("/resource")
    fun uploadObjects(
        @RequestParam("path") path: String,
        @RequestParam("file") multipartFileList: List<MultipartFile>,
    ): ResponseEntity<List<DataSuccessUploadedDto>> {

        val personId = personService.getCurrentUserId()
        val fileDtoList = multipartFileList.map {
            DataUploadDto(personId, path, streamProvider = { it.inputStream }, it.originalFilename!!, it.size)
        }

        val dataSuccessUploadedDtoList: List<DataSuccessUploadedDto> = fileStorageFacade.uploadList(fileDtoList)

        val statusCode = if (dataSuccessUploadedDtoList.size == fileDtoList.size) {
            HttpStatus.CREATED
        } else {
            HttpStatus.CONFLICT
        }

        return ResponseEntity.status(statusCode).body(dataSuccessUploadedDtoList)
    }

    @PostMapping("/directory")
    fun createDirectory(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty")
        path: String
    ): ResponseEntity<DirectoryResponseDto> {
        val result = fileStorageFacade.createDirectory(path)
        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @GetMapping("/directory")
    fun getDirInfoContent(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику
        path: String
    ): ResponseEntity<List<DataSuccessUploadedDto>> {

        val normalizedPath = path.ifEmpty { "/" }

        //todo добавить регуляркуу в параметры метода, чтобы путь начинался и кончался на /
        val personId = personService.getCurrentUserId()
        val directoryMetaDataDto = DirectoryMetaDataDto(personId, normalizedPath)
        val resultList = fileStorageFacade.getDirInfoContent(directoryMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(resultList)
    }

    @GetMapping("/resource")
    fun getResourceInfo(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику
        path: String
    ): ResponseEntity<DataSuccessUploadedDto> {

        val normalizedPath = path.ifEmpty { "/" }

        //todo добавить регуляркуу в параметры метода, чтобы путь начинался и кончался на /
        val personId = personService.getCurrentUserId()
        val directoryMetaDataDto = DirectoryMetaDataDto(personId, normalizedPath)

        val result = fileStorageFacade.getResourceInfo(directoryMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(result)
    }
}