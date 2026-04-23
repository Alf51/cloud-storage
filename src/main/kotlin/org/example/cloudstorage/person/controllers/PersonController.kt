package org.example.cloudstorage.person.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.example.cloudstorage.common.controllers.GlobalControllerAdvice
import org.example.cloudstorage.person.dto.UsernameDto
import org.example.cloudstorage.person.PersonService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/user")
@Tag(name = "person-controller", description = "Работа с текущим пользователем")
class PersonController(
    val personService: PersonService
) {

    @Operation(
        summary = "Получение текущего пользователя",
        description = "Возвращает логин (username) авторизованного пользователя. Требуется наличие куки JSESSIONID."
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Успешный ответ",
            content = [Content(schema = Schema(implementation = UsernameDto::class))]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Пользователь не авторизован (отсутствует или недействительна кука)",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Неизвестная ошибка",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        )
    )
    @GetMapping("/me")
    fun getLoginUser(): ResponseEntity<UsernameDto> {
        val login = personService.getLogin()
        return ResponseEntity.ok().body(UsernameDto(login))
    }
}