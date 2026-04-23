package org.example.cloudstorage.security.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegistrationPersonRequestDto(
    @field:NotBlank(message = "{validation.not-blank}")
    @field:Size(min = 3, message = "{validation.person.username.size}")
    val username: String,

    @field:NotBlank(message = "{validation.not-blank}")
    @field:Size(min = 4, message = "{validation.person.password.size}")
    val password: String,

    val name: String?
)
