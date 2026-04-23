package org.example.cloudstorage.security.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.example.cloudstorage.common.controllers.GlobalControllerAdvice
import org.example.cloudstorage.security.dto.AuthClientDto
import org.example.cloudstorage.security.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.security.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.person.dto.UsernameDto
import org.example.cloudstorage.person.mapper.PersonMapper
import org.example.cloudstorage.security.AuthService
import org.example.cloudstorage.person.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth/")
@Tag(name = "auth-controllers", description = "Регистрация и авторизация пользователей")
class AuthController(
    private val authService: AuthService,
    private val personMapper: PersonMapper,
    private val personService: PersonService,
) {

    @Operation(
        summary = "Авторизация пользователя",
        description = "Проверяет логин и пароль, при успехе создает сессию и возвращает куку SESSION"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Авторизация успешна",
            content = [Content(schema = Schema(implementation = UsernameDto::class))]
        ),
        ApiResponse(
            responseCode = "400",
            description = "Ошибки валидации",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Неверные данные (пользователь не найден или пароль неправильный)",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Неизвестная ошибка",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        )
    )
    @PostMapping("/sign-in")
    fun makeLogin(
        @Parameter(description = "Учетные данные пользователя")
        @RequestBody dto: AuthClientDto,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<UsernameDto> {
        authService.authPerson(dto, request, response)
        return ResponseEntity.ok().body(UsernameDto(dto.username))
    }

    @Operation(
        summary = "Регистрация пользователя",
        description = "Создает нового пользователя. При успехе сразу создает сессию и выставляет куку."
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "201",
            description = "Пользователь успешно создан",
            content = [Content(schema = Schema(implementation = RegistrationPersonResponseDto::class))]
        ),
        ApiResponse(
            responseCode = "400",
            description = "Ошибки валидации (например, слишком короткий username)",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        ),
        ApiResponse(
            responseCode = "409",
            description = "Имя пользователя (username) уже занято",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Неизвестная ошибка",
            content = [Content(schema = Schema(implementation = GlobalControllerAdvice.ErrorAnswer::class))]
        )
    )
    @PostMapping("/sign-up")
    fun makeRegistration(
        @Parameter(description = "Данные для регистрации")
        @RequestBody @Valid dto: RegistrationPersonRequestDto,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<RegistrationPersonResponseDto> {
        val result = personService.register(dto)

        //по тз: при регистрации юзеру сразу создаётся сессия и выставляется кука.
        val authClientDto = personMapper.toAuthClientDto(dto)
        authService.authPerson(authClientDto, request, response)

        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }
}