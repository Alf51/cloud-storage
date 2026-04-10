package org.example.cloudstorage.storage.dto

import jakarta.validation.constraints.NotBlank

data class ResponseMoveResourceDto(
    @field:NotBlank(message = "{validation.not-blank}")
    val from: String,

    @field:NotBlank(message = "{validation.not-blank}")
    val to: String,
)
