package org.example.cloudstorage.storage.config

import io.minio.BucketExistsArgs
import io.minio.MakeBucketArgs
import io.minio.MinioClient
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class MinioInitializer(
    private val minioClient: MinioClient,
    private val minioProperties: MinioProperties,
): CommandLineRunner {

    override fun run(vararg args: String?) {
        val bucketName = minioProperties.bucketName
        val isExistBucket = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())

        //todo в Kotlin стиле
        if (!isExistBucket) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build())
            log.info("Bucket $bucketName was created")
        } else {
            log.info("Bucket $bucketName is already exists")
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(MinioInitializer::class.java);
    }
}