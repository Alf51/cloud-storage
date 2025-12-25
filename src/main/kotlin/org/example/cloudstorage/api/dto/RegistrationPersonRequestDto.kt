package org.example.cloudstorage.api.dto

data class RegistrationPersonRequestDto(
    //todo добавить валидацию + в параметрах контролера укажи
    val username: String,
    val password: String,
    val name: String?
)
