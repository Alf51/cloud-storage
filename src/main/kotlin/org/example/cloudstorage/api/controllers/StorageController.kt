package org.example.cloudstorage.api.controllers

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.*
import org.example.cloudstorage.usecases.services.PersonService
import org.springframework.http.*
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody
import java.nio.charset.StandardCharsets
import java.util.*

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
            ResourceUploadDto(personId, path, streamProvider = { it.inputStream }, it.originalFilename!!, it.size)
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

    @GetMapping("/resource/trash")
    fun getTrash(): ResponseEntity<List<TrashResourcesDto>> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.getTrash(personId)

        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @PatchMapping("/resource/restore")
    fun restoreResource(@RequestBody @Valid responseDto: ResponseTrashResourceDto): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val moveResourceDto = ShortTrashResourcesDto(personId, UUID.fromString(responseDto.uuid))
        fileStorageFacade.restoreResource(moveResourceDto)

        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/resource/delete")
    fun deleteResource(@RequestBody @Valid responseDto: ResponseTrashResourceDto): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val dto = ShortTrashResourcesDto(personId, UUID.fromString(responseDto.uuid))
        fileStorageFacade.deleteResource(dto)

        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/resource")
    fun markAsDelete(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику, но для удаления точно оставить
        path: String
    ): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        fileStorageFacade.markAsDelete(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }

    @GetMapping("/resource/download")
    fun download(
        @RequestParam("path")
        @NotBlank(message = "Path can not be empty") //todo можно вынести в статику, но для удаления точно оставить
        path: String
    ): ResponseEntity<StreamingResponseBody> {
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        val result = fileStorageFacade.download(resourceMetaDataDto)

        val contentDisposition = ContentDisposition.attachment()
            .filename(result.name, StandardCharsets.UTF_8)
            .build()
            .toString()

        return ResponseEntity
            .ok()
            .contentType(result.mediaType)
            .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
            .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, HttpHeaders.CONTENT_DISPOSITION)
            .body(result.streamBody)
    }

    @GetMapping("/resource/search")
    fun search(
        @RequestParam("query")
        @NotBlank(message = "query can not be empty")
        query: String
    ): ResponseEntity<List<ResourceSuccessUploadedDto>> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.search(personId, query)
        return ResponseEntity.status(HttpStatus.OK).body(result)
    }
}