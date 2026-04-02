package org.example.cloudstorage.api.controllers

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.usecases.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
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
    ): ResponseEntity<List<ResourceSuccessUploadedDto>> {

        val personId = personService.getCurrentUserId()
        val fileDtoList = multipartFileList.map {
            DataUploadDto(personId, path, streamProvider = { it.inputStream }, it.originalFilename!!, it.size)
        }

        val resourceSuccessUploadedDtoList: List<ResourceSuccessUploadedDto> = fileStorageFacade.uploadList(fileDtoList)

        val statusCode = if (resourceSuccessUploadedDtoList.size == fileDtoList.size) {
            HttpStatus.CREATED
        } else {
            HttpStatus.CONFLICT
        }

        return ResponseEntity.status(statusCode).body(resourceSuccessUploadedDtoList)
    }

    @PostMapping("/directory")
    fun createDirectory(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty")
        path: String
    ): ResponseEntity<DirectoryResponseDto> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.createDirectory(path, personId)
        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @GetMapping("/directory")
    fun getDirInfoContent(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику
        path: String
    ): ResponseEntity<List<ResourceSuccessUploadedDto>> {
        //todo добавить регуляркуу в параметры метода, чтобы путь начинался и кончался на /
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        val resultList = fileStorageFacade.getDirInfoContent(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(resultList)
    }

    @GetMapping("/resource")
    fun getResourceInfo(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику
        path: String
    ): ResponseEntity<ResourceSuccessUploadedDto> {

        //todo добавить регуляркуу в параметры метода, чтобы путь начинался и кончался на /
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)

        val result = fileStorageFacade.getResourceInfo(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @PatchMapping("/resource/move")
    fun moveResource(@RequestBody @Valid responseDto: ResponseMoveResourceDto): ResponseEntity<ResourceSuccessUploadedDto> {
        val personId = personService.getCurrentUserId()
        val moveResourceDto = MoveResourceDto(personId, responseDto.from, responseDto.to)
        val result = fileStorageFacade.moveResource(moveResourceDto)

        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @DeleteMapping("/resource")
    fun deleteResource(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику, но для удаления точно оставить
        path: String
    ): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        fileStorageFacade.markAsDelete(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }
}