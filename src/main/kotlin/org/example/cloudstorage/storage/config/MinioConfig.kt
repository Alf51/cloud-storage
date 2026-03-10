package org.example.cloudstorage.storage.config

import io.minio.MinioClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MinioConfig(
) {

    @Bean
    fun minioClient(minIOProperties: MinioProperties): MinioClient =
        MinioClient.builder()
            .endpoint(minIOProperties.endpoint)
            .credentials(minIOProperties.accessKey, minIOProperties.secretKey)
            .build()

}