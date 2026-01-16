package org.example.cloudstorage.api.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegistrationPersonRequestDto(
    @field:NotBlank(message = "{validation.person.username.not-blank}")
    @field:Size(min = 3, message = "{validation.person.username.size}")
    val username: String,

    @field:NotBlank(message = "{validation.person.password.not-blank}")
    @field:Size(min = 4, message = "{validation.person.password.size}")
    val password: String,

    val name: String?
)
