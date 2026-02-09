package org.example.cloudstorage.storage.impl

import io.minio.MinioClient
import io.minio.PutObjectArgs
import io.minio.StatObjectArgs
import io.minio.errors.ErrorResponseException
import io.minio.errors.MinioException
import org.example.cloudstorage.storage.api.FileStorage
import org.example.cloudstorage.storage.config.MinioProperties
import org.example.cloudstorage.storage.dto.DataBatch
import org.example.cloudstorage.storage.dto.StorageDataType
import org.example.cloudstorage.storage.dto.DataSuccessUploadedDto
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.example.cloudstorage.storage.exceptions.DataNotUniqueException
import org.example.cloudstorage.usecases.services.PersonService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream
import java.nio.file.Path

@Service
class MinIOService(
    private val minioClient: MinioClient,
    private val personService: PersonService,
    private val minioProperties: MinioProperties
) : FileStorage {

    override fun uploadFiles(dataUploadDtoList: List<DataUploadDto>): DataBatch {
        val successList = mutableListOf<DataSuccessUploadedDto>()
        var isUniqueData = true //todo очень не хорошо флаги в приницпе делать + менять ещё и в коде. Надо отрефакторить

        //todo добавить обработку ошибок или по ТЗ сразу проверить, что нет конфликтов и если есть, то кидать 409
        dataUploadDtoList.forEach {
            //todo поменять на колин стиль или отверфакторит и переписать
            //todo + можно в котилин стиле ловить
            try {
                successList.add(uploadData(it))
            } catch (e: DataNotUniqueException) {
                log.debug("${e.message}")
                isUniqueData = false
            }

        }

        log.info("Successfully uploaded ${successList.size} files out of ${dataUploadDtoList.size}")
        return DataBatch(successList, isUniqueData) //todo очень плохо с флагом.
    }

    //todo А может это метод сделать приватным ?
    private fun uploadData(dataUploadDto: DataUploadDto): DataSuccessUploadedDto {
        //todo в Kotlin стиле
        try {
            //todo А я могу доставать id из контекста ? А не из БД ? Я же могу сразу положить id в контекст ?
            // + я могу вообще весь этот блок вынести в метод по получению objectKey, мб ток userRootKey отсавить
            //  + какждый раз запращивать id думаю не стоит, либо сразу принимать userRootKey, либо принимать id
            val id = personService.getUserId()
            val userRootKey = "user-$id-files"
            val isDir: Boolean = dataUploadDto.dataName.endsWith('/')
            val prefixDir = if (isDir) "/" else ""

            val objectKey = Path.of(userRootKey, dataUploadDto.path, dataUploadDto.dataName).normalize().toString()
                .replace('\\', '/') + prefixDir

            //проверяем уникальность объекта, мб в БД перенести
            checkUniqueObject(objectKey)

//            fileUploadDto.inputStream.use {
//                {

            //todo в целом можно много чего на методы разбить
            val type = if (isDir) {
                StorageDataType.DIRECTORY
            } else {
                StorageDataType.FILE
            }

            val stream = if (isDir) {
                ByteArrayInputStream(ByteArray(0))
            } else {
                dataUploadDto.inputStream
            }


            //todo - а надо ли стрим закрывать ?
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioProperties.bucketName)
                    .`object`(objectKey)
                    .stream(stream, dataUploadDto.size, -1) //-1 вычисление чанка автоматически
                    .build()
            )
//                }

//            }


            //todo костыльно, подумать как мб сделать по другому + мб по красивее написать или слеш в конце проверять, так быстрее ?
//            val fileRegex = Regex(""".*\.[a-zA-Z0-9]+$""")
            //todo название хз.. да вообще всё вынести в методы ?
            val uploadedDataName = Path.of(objectKey).fileName.toString()

            //todo а по элегантней не сделать ? И название норм?
//            val pathWithoutRootPrefix = objectKey.replace(userRootKey, "").replace(uploadedDataName, "")
            val path = Path.of(objectKey).parent.toString()
            val pathWithoutRootPrefix = Path.of(userRootKey).relativize(Path.of(path))
                .toString() //путь из первой точки/аргумента во вторую точку/аргумент. Получаю отрезок.


            //todo поменять лог + если с ошибкой, то копить файлы, чтобы вернуть список
            log.trace("$uploadedDataName is success uploaded as path $pathWithoutRootPrefix")

            return DataSuccessUploadedDto(pathWithoutRootPrefix, uploadedDataName, dataUploadDto.size, type)

        } catch (e: MinioException) {
            log.warn("Error occurred $e")
            log.warn("Http trace: ${e.httpTrace()}")
            //todo добавить кастомную ошибку или подумать, что делать в случае ошибки
            throw e
        }
    }

    private fun checkUniqueObject(objectStorage: String) {
        //todo подумать над рефакторингом, типа и ошибки странно ловить, а вдруг друая ? Хотя там вроде одна
        //+ я тут полагаюсь на бибилотеку, тесты 100% нужны на эту часть
        try {
            minioClient.statObject(StatObjectArgs
                .builder()
                .bucket(minioProperties.bucketName)
                .`object`(objectStorage)
                .build())

            //todo можно в котлин стиле сделать
            throw DataNotUniqueException("object: $objectStorage is already existed")
        } catch (e: ErrorResponseException) {
            log.trace("object: $objectStorage is unique")
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(MinIOService::class.java)
    }
}