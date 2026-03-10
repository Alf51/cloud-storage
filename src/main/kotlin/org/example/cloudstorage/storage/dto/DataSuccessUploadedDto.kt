package org.example.cloudstorage.storage.dto

//todo а надо ?
data class DataSuccessUploadedDto(
    val path: String, //todo добавить валидацию, проверить начало и конец с /.. хотя это же ответ, можно и не валидировать
    val name: String,
    val size: Long?,
    val type: StorageDataType,
)
