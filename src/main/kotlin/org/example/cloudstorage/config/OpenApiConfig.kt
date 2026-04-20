package org.example.cloudstorage.config

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.info.Info
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.PathItem
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@OpenAPIDefinition(
    info = Info(
        title = "Cloud Storage API",
        description = "API для облачного хранилища файлов",
        version = "1.0.0"
    )
)
@SecurityScheme(
    name = "jsessionid",
    `in` = SecuritySchemeIn.COOKIE,
    type = SecuritySchemeType.HTTP,
    paramName = "JSESSIONID"
)
class OpenApiConfig {

    @Bean
    fun customOpenApiCustomizer(): OpenApiCustomizer {
        return OpenApiCustomizer { openApi ->

            val errorSchema = Schema<Any>().apply {
                addProperty("message", Schema<String>().type("string").example("Текст ошибки"))
                addProperty("timestamp", Schema<Long>().type("integer").format("int64").example(1713456789000L))
            }

            val logoutOperation = Operation().apply {
                summary = "Выход из аккаунта (логаут)"
                description = "Завершает текущую сессию пользователя и удаляет куку."
                tags = listOf("auth-controllers")
                responses = ApiResponses().apply {
                    addApiResponse("204", ApiResponse().description("Успешный выход. Тело ответа пустое."))
                    addApiResponse("401", ApiResponse()
                        .description("Запрос исполняется неавторизованным юзером")
                        .content(Content().addMediaType("application/json", MediaType().schema(errorSchema)))
                    )
                    addApiResponse("500", ApiResponse()
                        .description("Неизвестная ошибка")
                        .content(Content().addMediaType("application/json", MediaType().schema(errorSchema)))
                    )
                }
            }

            openApi.paths.addPathItem(
                "/api/auth/sign-out",
                PathItem().post(logoutOperation)
            )
        }
    }
}