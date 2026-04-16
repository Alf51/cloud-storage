package org.example.cloudstorage.usecases.services

import com.fasterxml.jackson.databind.ObjectMapper
import com.redis.testcontainers.RedisContainer
import org.assertj.core.api.Assertions.assertThat
import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.persistence.entity.Person
import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.TestConstructor
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.testcontainers.containers.MinIOContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName


//todo грокнуть весь класс + по всем анотациям разобраться, мб ГПТ даст ссылки где про это с нуля почитать
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc //todo грокнуть что значит и почему
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class PersonServiceIntegrationTest(
    val personRepository: PersonRepository,
    val mockMvc: MockMvc,
    val objectMapper: ObjectMapper,
    val passwordEncoder: PasswordEncoder,
) {

    @BeforeEach
    fun cleanup() {
        personRepository.deleteAll()
    }


    @Test
    fun `should save user when data is valid `() {
        val requestDto = RegistrationPersonRequestDto("dok", "1234", "Ivan")
        val json: String = objectMapper.writeValueAsString(requestDto)

        //when
        val mvcResult: MvcResult = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andReturn()


        val savedPerson = personRepository.findByLogin(requestDto.username)
        val bodyResult = objectMapper.readValue<RegistrationPersonResponseDto>(
            mvcResult.response.contentAsString,
            RegistrationPersonResponseDto::class.java
        )

        assertThat(savedPerson).isNotNull
        assertThat(mvcResult.response.status).isEqualTo(HttpStatus.CREATED.value())
        assertThat(bodyResult.username).isEqualTo(requestDto.username)
        assertThat(savedPerson?.login).isEqualTo(requestDto.username)
        assertThat(savedPerson?.name).isEqualTo(requestDto.name)
    }

    @Test
    fun `should error when login is already exists`() {
        val login = "dok"
        val existingPerson = Person()
        existingPerson.login = login
        existingPerson.name = "Alex"
        existingPerson.password = passwordEncoder.encode("1234")

        personRepository.save(existingPerson)

        val requestDto = RegistrationPersonRequestDto(login, "1234", "Ivan")
        val json: String = objectMapper.writeValueAsString(requestDto)

        //when
        val mvcResult: MvcResult = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andReturn()

        val oldSavedPerson = personRepository.findByLogin(requestDto.username)

        assertThat(oldSavedPerson).isNotNull
        assertThat(mvcResult.response.status).isEqualTo(HttpStatus.CONFLICT.value())
        assertThat(oldSavedPerson?.name).isEqualTo(existingPerson.name)
    }

    companion object {
        @Container
        @ServiceConnection
        var postgres = PostgreSQLContainer("postgres:18.1-alpine3.23")

        @Container
        val minio: MinIOContainer = MinIOContainer("minio/minio:RELEASE.2023-09-04T19-57-37Z")
            .withUserName("testuser")
            .withPassword("testpassword");

        @Container
        val redis: RedisContainer = RedisContainer(DockerImageName.parse("redis:8.6.2-alpine")).withExposedPorts(6379)

        @JvmStatic
        @DynamicPropertySource
        //todo
        fun configureProperties(registry: DynamicPropertyRegistry) {
            registry.add("minio.endpoint") { "http://${minio.host}:${minio.getMappedPort(9000)}" }
            registry.add("minio.access-key") { "testuser" }
            registry.add("minio.secret-key") { "testpassword" }
            registry.add("minio.bucket-name") { "test-bucket" }
            registry.add("spring.data.redis.host") { redis.host }
            registry.add("spring.data.redis.port") { redis.getMappedPort(6379).toString() }
        }
    }
}