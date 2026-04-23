package org.example.cloudstorage.config

import com.redis.testcontainers.RedisContainer
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MinIOContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

abstract class BaseConfigIntegrationTest {
    companion object {
        @JvmStatic
        val bucketName = "test-bucket"

        @ServiceConnection
        var postgres = PostgreSQLContainer("postgres:18.1-alpine3.23")

        val minio: MinIOContainer = MinIOContainer("minio/minio:RELEASE.2023-09-04T19-57-37Z")
            .withUserName("testuser")
            .withPassword("testpassword");

        @ServiceConnection
        val redis: RedisContainer = RedisContainer(DockerImageName.parse("redis:8.6.2-alpine")).withExposedPorts(6379)

        @JvmStatic
        @DynamicPropertySource
        fun configureProperties(registry: DynamicPropertyRegistry) {
            registry.add("minio.endpoint") { "http://${minio.host}:${minio.getMappedPort(9000)}" }
            registry.add("minio.access-key") { "testuser" }
            registry.add("minio.secret-key") { "testpassword" }
            registry.add("minio.bucket-name") { bucketName }
            registry.add("spring.data.redis.host") { redis.host }
            registry.add("spring.data.redis.port") { redis.getMappedPort(6379).toString() }
        }

        init {
            postgres.start()
            minio.start()
            redis.start()
        }
    }
}