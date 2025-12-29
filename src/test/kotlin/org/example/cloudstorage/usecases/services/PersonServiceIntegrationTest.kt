package org.example.cloudstorage.usecases.services

import com.fasterxml.jackson.databind.ObjectMapper
import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.persistence.entity.Person
import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.TestConstructor
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.assertEquals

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
        val requestDto = RegistrationPersonRequestDto("dok", "123", "Ivan")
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

        assertNotNull(savedPerson)
        assertEquals(mvcResult.response.status, HttpStatus.OK.value())
        assertEquals(bodyResult.username, requestDto.username)
        assertEquals(savedPerson.login, requestDto.username)
        assertEquals(savedPerson.name, requestDto.name)
    }

    @Test
    fun `should error when login is already exists`() {
        val login = "dok"
        val existingPerson = Person()
        existingPerson.login = login
        existingPerson.name = "Alex"
        existingPerson.password = passwordEncoder.encode("123")

        personRepository.save(existingPerson)

        val requestDto = RegistrationPersonRequestDto(login, "123", "Ivan")
        val json: String = objectMapper.writeValueAsString(requestDto)

        //when
        val mvcResult: MvcResult = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andReturn()

        val oldSavedPerson = personRepository.findByLogin(requestDto.username)

        assertNotNull(oldSavedPerson)
        assertEquals(mvcResult.response.status, HttpStatus.CONFLICT.value())
        assertEquals(oldSavedPerson.name, existingPerson.name)
    }

    companion object {
        @Container
        @ServiceConnection
        var postgres = PostgreSQLContainer("postgres:18.1-alpine3.23")
    }
}