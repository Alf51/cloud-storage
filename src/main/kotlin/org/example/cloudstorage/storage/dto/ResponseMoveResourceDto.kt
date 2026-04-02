package org.example.cloudstorage.storage.dto

import jakarta.validation.constraints.NotBlank

data class ResponseMoveResourceDto(
    @field:NotBlank(message = "{validation.person.resource.move.not-blank}")
    val from: String,

    @field:NotBlank(message = "{validation.person.resource.move.not-blank}")
    val to: String,
)
