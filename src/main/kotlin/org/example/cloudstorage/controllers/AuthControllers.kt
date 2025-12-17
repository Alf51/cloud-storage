package org.example.cloudstorage.controllers

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.example.cloudstorage.dto.AuthClientDto
import org.example.cloudstorage.dto.RegistrationPersonDto
import org.example.cloudstorage.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthControllers(
    private val personService: PersonService,
    private val securityContextRepository: SecurityContextRepository,
) {

    @PostMapping("/login")
    fun makeLogin(@RequestBody dto: AuthClientDto, request: HttpServletRequest, response: HttpServletResponse): ResponseEntity<HttpStatus> {
        //А равзе задача контролера не принят запрос и перематить для сервиса ?
        personService.makeLogin(dto, request, response)
        return ResponseEntity<HttpStatus>(HttpStatus.OK)
    }

    @GetMapping("/test")
    fun getTestData(): ResponseEntity<HttpStatus> {
        return ResponseEntity<HttpStatus>(HttpStatus.OK)
    }

    @PostMapping("/registration")
    fun makeRegistration(@RequestBody dto: RegistrationPersonDto): ResponseEntity<HttpStatus> {
        //А равзе задача контролера не принят запрос и перематить для сервиса ?
        //todo перенести мапинг в сервис + грокнуть про лази эксепшон и почему он возможен

        personService.register(dto);
        return ResponseEntity<HttpStatus>(HttpStatus.OK)
    }
}