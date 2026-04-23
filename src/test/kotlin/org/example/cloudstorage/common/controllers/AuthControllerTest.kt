package org.example.cloudstorage.common.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.example.cloudstorage.security.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.person.mapper.PersonMapper
import org.example.cloudstorage.config.MessageSourceConfig
import org.example.cloudstorage.config.security.AuditLogoutHandler
import org.example.cloudstorage.config.security.SecurityConfiguration
import org.example.cloudstorage.person.PersonService
import org.example.cloudstorage.common.validation.ErrorValidatorMessage
import org.junit.jupiter.api.Test
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.MessageSource
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.TestConstructor
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import java.util.*
import org.assertj.core.api.Assertions.assertThat
import org.example.cloudstorage.security.AuthService
import org.example.cloudstorage.security.controllers.AuthController
import org.example.cloudstorage.storage.api.FileStorageFacade

@WebMvcTest(AuthController::class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Import(
    ErrorValidatorMessage::class,
    SecurityConfiguration::class,
    AuditLogoutHandler::class,
    MessageSourceConfig::class,
    AuthService::class,
)
class AuthControllerTest(
    private val objectMapper: ObjectMapper,
    private val mockMvc: MockMvc,
    private val messageSource: MessageSource
) {

    @MockitoBean
    lateinit var personService: PersonService

    @MockitoBean
    lateinit var personMapper: PersonMapper

    @MockitoBean
    lateinit var fileStorageFacade: FileStorageFacade


    @Test
    fun `should return status 400 when register register data is not valid`() {
        val requestDto = RegistrationPersonRequestDto("d", "", "Ivan")
        val json: String = objectMapper.writeValueAsString(requestDto)
        val locale = Locale.forLanguageTag("ru-RU")
        val errorLoginMessageSize = messageSource.getMessage("validation.person.username.size", null, locale)
        val errorPasswordMessageNotBlank =
            messageSource.getMessage("validation.not-blank", null, locale)

        //when
        val mvcResult: MvcResult = mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .with(csrf())
                .locale(locale)
        ).andReturn()

        val responseJson = mvcResult.response.getContentAsString(Charsets.UTF_8)
        val responseMap = objectMapper.readValue(responseJson, Map::class.java)
        val actualMessage = responseMap["message"] as String

        assertThat(mvcResult.response.status).isEqualTo(HttpStatus.BAD_REQUEST.value())
        assertThat(actualMessage)
            .isNotEmpty()
            .contains(errorPasswordMessageNotBlank)
            .contains(errorLoginMessageSize)
    }
}