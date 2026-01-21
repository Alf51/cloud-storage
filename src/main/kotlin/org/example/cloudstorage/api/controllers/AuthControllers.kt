package org.example.cloudstorage.api.controllers

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.example.cloudstorage.api.dto.AuthClientDto
import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.api.dto.UsernameDto
import org.example.cloudstorage.api.dto.mapper.PersonMapper
import org.example.cloudstorage.storage.api.FileStorage
import org.example.cloudstorage.usecases.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth/")
class AuthControllers(
    private val personService: PersonService,
    private val personMapper: PersonMapper,
    private val fileStorage: FileStorage
) {

    @PostMapping("/sign-in")
    fun makeLogin(
        @RequestBody dto: AuthClientDto,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<UsernameDto> {
        personService.makeLogin(dto, request, response)
        return ResponseEntity.ok().body(UsernameDto(dto.username))
    }

    //todo убрать
    @GetMapping("/test")
    fun getTestData(): ResponseEntity<HttpStatus> {
        fileStorage.createFile()
        return ResponseEntity<HttpStatus>(HttpStatus.OK)
    }

    @PostMapping("/sign-up")
    fun makeRegistration(
        @RequestBody @Valid dto: RegistrationPersonRequestDto,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<RegistrationPersonResponseDto> {
        val result = personService.register(dto)

        //по тз: при регистрации юзеру сразу создаётся сессия и выставляется кука.
        val authClientDto = personMapper.toAuthClientDto(dto)
        personService.makeLogin(authClientDto, request, response)

        return ResponseEntity.ok().body(result)
    }
}