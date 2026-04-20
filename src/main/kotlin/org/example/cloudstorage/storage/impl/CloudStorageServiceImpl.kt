package org.example.cloudstorage.storage.impl

import io.minio.*
import io.minio.errors.MinioException
import io.minio.messages.DeleteObject
import org.example.cloudstorage.storage.api.CloudStorageService
import org.example.cloudstorage.storage.config.MinioProperties
import org.example.cloudstorage.storage.dto.ResourceUploadDto
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.InputStream
import java.util.*


@Service
class CloudStorageServiceImpl(
    private val minioClient: MinioClient,
    private val minioProperties: MinioProperties,
) : CloudStorageService {

    override fun putInFileStorage(objectKey: String, resourceUploadDto: ResourceUploadDto) {
        try {
            resourceUploadDto.streamProvider().use { stream ->
                minioClient.putObject(
                    PutObjectArgs.builder()
                        .bucket(minioProperties.bucketName)
                        .`object`(objectKey)
                        .stream(stream, resourceUploadDto.size, -1) //-1 вычисление чанка автоматически
                        .build()
                )
            }
            log.trace("object success uploaded in storage: key=$objectKey, dataName=${resourceUploadDto.dataName}")
        } catch (e: MinioException) {
            logAndThrowException(e)
        }
    }

    override fun deleteResource(objectKey: String) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(minioProperties.bucketName)
                    .`object`(objectKey)
                    .build()
            )
            log.info("Resource deleted: key=$objectKey, bucket=${minioProperties.bucketName}")
        } catch (e: MinioException) {
            logAndThrowException(e)
        }
    }

    override fun getStream(objectKey: String): InputStream {
        try {
            val stream = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(minioProperties.bucketName)
                    .`object`(objectKey)
                    .build()
            )
            return stream
        } catch (e: MinioException) {
            logAndThrowException(e)
        }
        return InputStream.nullInputStream()
    }

    override fun deleteResource(objectKeyList: List<String>) {
        try {
            val objects = objectKeyList.map { DeleteObject(it) }

            val resultsError = minioClient.removeObjects(
                RemoveObjectsArgs.builder()
                    .bucket(minioProperties.bucketName)
                    .objects(objects)
                    .build()
            )

            for (result in resultsError) {
                val error = result.get()
                println("Error in deleting object ${error.objectName()}; ${error.message()}")
            }

            log.info("Resources deleted: keyList=$objectKeyList")
        } catch (e: MinioException) {
            logAndThrowException(e)
        }
    }

    override fun getUuids(): Set<UUID> {
        return minioClient.listObjects(
            ListObjectsArgs.builder()
                .bucket(minioProperties.bucketName)
                .recursive(true)
                .build()
        ).mapNotNull { item ->
            val key = item.get().objectName().substringAfterLast("/")
            runCatching { UUID.fromString(key) }.getOrNull()
        }.toSet()
    }

    private fun logAndThrowException(e: MinioException) {
        log.warn("Storage error occurred $e")
        throw e
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(this::class.java)
    }
}