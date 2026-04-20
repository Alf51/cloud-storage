package org.example.cloudstorage.api.controllers

import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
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
@RequestMapping("/api")
@Tag(name = "storage-controller", description = "Работа с файлами, папками и корзиной")
class StorageController(
    private val fileStorageFacade: FileStorageFacade,
    private val personService: PersonService,
) {

    @Operation(summary = "Загрузка файлов (Upload)")
    @PostMapping("/resource", consumes = ["multipart/form-data"])
    fun uploadObjects(
        @Parameter(description = "Путь загрузки", example = "folder1/")
        @RequestParam("path") path: String,

        @Parameter(description = "Список файлов для загрузки")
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

    @Operation(summary = "Создание пустой папки")
    @ApiResponses(
        ApiResponse(
            responseCode = "201",
            description = "Папка успешно создана",
            content = [Content(schema = Schema(implementation = DirectoryResponseDto::class))]
        ),
        ApiResponse(responseCode = "400", description = "Невалидный путь"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "409", description = "Папка уже существует")
    )
    @PostMapping("/directory")
    fun createDirectory(
        @RequestParam("path")
        @NotBlank(message = "{validation.storage.path}")
        path: String
    ): ResponseEntity<DirectoryResponseDto> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.createDirectory(path, personId)
        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @Operation(summary = "Получение информации о содержимом папки")
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Список ресурсов в папке",
            content = [Content(array = ArraySchema(schema = Schema(implementation = ResourceSuccessUploadedDto::class)))]
        ),
        ApiResponse(responseCode = "400", description = "Невалидный путь"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "404", description = "Папка не существует")
    )
    @GetMapping("/directory")
    fun getDirInfoContent(
        @RequestParam("path")
        @NotBlank(message = "{validation.storage.path}")
        path: String
    ): ResponseEntity<List<ResourceSuccessUploadedDto>> {
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        val resultList = fileStorageFacade.getDirInfoContent(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(resultList)
    }

    @Operation(summary = "Получение информации о конкретном ресурсе")
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Информация о ресурсе",
            content = [Content(schema = Schema(implementation = ResourceSuccessUploadedDto::class))]
        ),
        ApiResponse(responseCode = "400", description = "Невалидный путь"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "404", description = "Ресурс не найден")
    )
    @GetMapping("/resource")
    fun getResourceInfo(
        @RequestParam("path")
        @NotBlank(message = "{validation.storage.path}")
        path: String
    ): ResponseEntity<ResourceSuccessUploadedDto> {

        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)

        val result = fileStorageFacade.getResourceInfo(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @Operation(
        summary = "Переименование или перемещение ресурса",
        description = "Примечание: В исходном ТЗ для этой операции указан метод GET. Однако, в соответствии с принципами REST (изменение состояния сервера не должно происходить через GET), здесь архитектурно оправданно используется метод PATCH."
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Успешное перемещение",
            content = [Content(schema = Schema(implementation = ResourceSuccessUploadedDto::class))]
        ),
        ApiResponse(responseCode = "400", description = "Ошибка валидации запроса"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "404", description = "Исходный ресурс не найден"),
        ApiResponse(responseCode = "409", description = "Конфликт (ресурс с новым именем уже существует)")
    )
    @PatchMapping("/resource/move")
    fun moveResource(@RequestBody @Valid responseDto: ResponseMoveResourceDto): ResponseEntity<ResourceSuccessUploadedDto> {
        val personId = personService.getCurrentUserId()
        val moveResourceDto = MoveResourceDto(personId, responseDto.from, responseDto.to)
        val result = fileStorageFacade.moveResource(moveResourceDto)

        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @Operation(summary = "Получить содержимое корзины")
    @ApiResponse(
        responseCode = "200",
        description = "Список удаленных ресурсов",
        content = [Content(array = ArraySchema(schema = Schema(implementation = TrashResourcesDto::class)))]
    )
    @GetMapping("/resource/trash")
    fun getTrash(): ResponseEntity<List<TrashResourcesDto>> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.getTrash(personId)

        return ResponseEntity.status(HttpStatus.OK).body(result)
    }

    @Operation(summary = "Восстановить ресурс из корзины")
    @ApiResponse(responseCode = "204", description = "Ресурс успешно восстановлен")
    @PatchMapping("/resource/restore")
    fun restoreResource(@RequestBody @Valid responseDto: ResponseTrashResourceDto): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val moveResourceDto = ShortTrashResourcesDto(personId, UUID.fromString(responseDto.uuid))
        fileStorageFacade.restoreResource(moveResourceDto)

        return ResponseEntity.noContent().build()
    }

    @Operation(
        summary = "Окончательное удаление ресурса из корзины",
        description = "Удаляет ресурс безвозвратно. (Метод не из основного ТЗ, добавлен для работы с корзиной)"
    )
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "Успешно удалено (без тела ответа)"),
        ApiResponse(responseCode = "400", description = "Невалидный UUID"),
        ApiResponse(responseCode = "401", description = "Не авторизован")
    )
    @DeleteMapping("/resource/delete")
    fun deleteResource(@RequestBody @Valid responseDto: ResponseTrashResourceDto): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val dto = ShortTrashResourcesDto(personId, UUID.fromString(responseDto.uuid))
        fileStorageFacade.deleteResource(dto)

        return ResponseEntity.noContent().build()
    }

    @Operation(
        summary = "Удаление ресурса (перемещение в корзину)",
        description = "Удаляет файл или папку по указанному пути (помечает как удаленные)."
    )
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "Успешно удалено (без тела ответа)"),
        ApiResponse(responseCode = "400", description = "Невалидный путь"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "404", description = "Ресурс не найден")
    )
    @DeleteMapping("/resource")
    fun markAsDelete(
        @RequestParam("path")
        @NotBlank(message = "{validation.storage.path}")
        path: String
    ): ResponseEntity<HttpStatus> {
        val personId = personService.getCurrentUserId()
        val resourceMetaDataDto = ResourceMetaDataDto(personId, path)
        fileStorageFacade.markAsDelete(resourceMetaDataDto)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }

    @Operation(
        summary = "Скачивание ресурса",
        description = "Скачивает файл как бинарный поток (application/octet-stream). Папка скачивается как ZIP-архив."
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Файл для скачивания",
            content = [Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)]
        ),
        ApiResponse(responseCode = "400", description = "Невалидный путь"),
        ApiResponse(responseCode = "401", description = "Не авторизован"),
        ApiResponse(responseCode = "404", description = "Ресурс не найден")
    )
    @GetMapping("/resource/download")
    fun download(
        @RequestParam("path")
        @NotBlank(message = "{validation.storage.path}")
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

    @Operation(summary = "Поиск файлов")
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Список найденных ресурсов",
            content = [Content(array = ArraySchema(schema = Schema(implementation = ResourceSuccessUploadedDto::class)))]
        ),
        ApiResponse(responseCode = "400", description = "Невалидный поисковый запрос"),
        ApiResponse(responseCode = "401", description = "Не авторизован")
    )
    @GetMapping("/resource/search")
    fun search(
        @RequestParam("query")
        @NotBlank(message = "{validation.storage.query}")
        query: String
    ): ResponseEntity<List<ResourceSuccessUploadedDto>> {
        val personId = personService.getCurrentUserId()
        val result = fileStorageFacade.search(personId, query)
        return ResponseEntity.status(HttpStatus.OK).body(result)
    }
}