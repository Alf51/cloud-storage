package org.example.cloudstorage.storage.impl

import io.minio.BucketExistsArgs
import io.minio.MakeBucketArgs
import io.minio.MinioClient
import io.minio.UploadObjectArgs
import io.minio.errors.MinioException
import org.example.cloudstorage.storage.api.FileStorage
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class MinIOService(
    private val minioClient: MinioClient
) : FileStorage {

    override fun createFile() {
        //todo в Kotlin стиле
        try {


//        G:\Project\roadmap\project6\Backend Cloud file storage\testFiles\hello.txt

            val objectName = "hello.txt"
            val fileName = "G:\\Project\\roadmap\\project6\\Backend Cloud file storage\\testFiles\\hello.txt"

            val testBucket = "bucket-dok"



            minioClient.uploadObject(
                UploadObjectArgs.builder()
                    .bucket(minioClient.listBuckets()!![0].name())
                    .`object`(objectName)
                    .filename(fileName)
                    .build()
            )


            log.info("$fileName is success uploaded as object $objectName")

        } catch (e: MinioException) {
            log.warn("Error occurred $e")
            log.warn("Http trace: ${e.httpTrace()}")
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(MinIOService::class.java)
    }
}