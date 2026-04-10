package org.example.cloudstorage.storage.dto

import jakarta.validation.constraints.NotBlank

data class ResponseTrashResourceDto(
    @field:NotBlank(message = "{validation.not-blank}")
    val uuid: String,
)
