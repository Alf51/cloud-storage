package org.example.cloudstorage.storage.dto

data class MoveResourceDto(
    val personId: Long,
    val from: String,
    val to: String,
)
