package org.example.cloudstorage.api.controllers

import org.example.cloudstorage.storage.api.FileStorage
import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
class StorageController(
    private val fileStorage: FileStorage
) {

    @PostMapping("/resource")
    //todo заменить FileDataDto на новый например FileDataDtoRequest
    fun upload(
        @RequestParam("path") path: String,
        @RequestParam("file") multipartFileList: List<MultipartFile>,
    ): ResponseEntity<List<DataSuccessUploadedDto>> {

        //todo проверить. А может ли path быть пустой ? Тогда 401 или заливать в рутовую папку ?


        val fileDtoList = multipartFileList.map {
            DataUploadDto(path, it.inputStream, it.originalFilename!!, it.size)
        }

        val dataSuccessUploadedDtoList: MutableList<DataSuccessUploadedDto> = mutableListOf()
//        if (fileDtoList.isNotEmpty()) {
        val dataBatch = fileStorage.uploadFiles(fileDtoList)
        dataSuccessUploadedDtoList.addAll(dataBatch.data)
//        }

        //StandardMultipartHttpServletRequest


//        multipartBodyFileList.forEach {
//            val curentFileName = it.originalFilename
//            log.info(curentFileName)
//        }

        //Мне нужен лист с упешными и не успешными файлами, а потом отдать список... если все успешные, то отдаём успешные,
        //если есть проблемы, то отдаём список проблемных файлов
        //а что мы преедадим в сервис ?
        //todo логировать ли ? Подумать
        //todo плохо по флагу орентироватся, надо менять логику
        val statusCode = if (dataBatch.isUniqueData) {
            HttpStatus.CREATED
        } else {
            HttpStatus.CONFLICT
        }

        return ResponseEntity.status(statusCode).body(dataSuccessUploadedDtoList)
    }
}