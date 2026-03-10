package org.example.cloudstorage.storage.impl

import io.minio.MinioClient
import io.minio.PutObjectArgs
import io.minio.errors.MinioException
import org.example.cloudstorage.storage.api.CloudStorageService
import org.example.cloudstorage.storage.config.MinioProperties
import org.example.cloudstorage.storage.dto.DataUploadDto
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class CloudStorageServiceImpl(
    private val minioClient: MinioClient,
    private val minioProperties: MinioProperties,
) : CloudStorageService {


    override fun putInFileStorage(objectKey: String, dataUploadDto: DataUploadDto) {
        try {
            dataUploadDto.streamProvider().use { stream ->
                minioClient.putObject(
                    PutObjectArgs.builder()
                        .bucket(minioProperties.bucketName)
                        .`object`(objectKey)
                        .stream(stream, dataUploadDto.size, -1) //-1 вычисление чанка автоматически
                        .build()
                )
            }
            log.trace("object success uploaded in storage: key=$objectKey, dataName=${dataUploadDto.dataName}")
        } catch (e: MinioException) {
            log.warn("Storage error occurred $e")
            throw e
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(this::class.java)
    }
}