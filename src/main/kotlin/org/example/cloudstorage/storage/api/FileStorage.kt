package org.example.cloudstorage.storage.api

import org.example.cloudstorage.storage.dto.DataBatch
import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.springframework.stereotype.Service

@Service
interface FileStorage {
    //todo сделать ответ, чтобы было понятно, что не загрузили
//    fun uploadData(dataUploadDto: DataUploadDto): DataSuccessUploadedDto
    fun uploadFiles(batch: List<DataUploadDto>): DataBatch
}