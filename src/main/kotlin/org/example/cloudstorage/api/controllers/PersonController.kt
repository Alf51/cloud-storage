package org.example.cloudstorage.api.controllers

import org.example.cloudstorage.api.dto.UsernameDto
import org.example.cloudstorage.usecases.services.PersonService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user")
class PersonController(
    val personService: PersonService
) {

    @GetMapping("/me")
    fun getLoginUser(): ResponseEntity<UsernameDto> {
        val login = personService.getLogin()
        return ResponseEntity.ok().body(UsernameDto(login))
    }
}