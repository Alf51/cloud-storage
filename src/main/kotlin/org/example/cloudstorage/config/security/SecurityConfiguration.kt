package org.example.cloudstorage.config.security

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfiguration(
    private val auditLogoutHandler: AuditLogoutHandler
) {
    @Value("\${spring.cors.url:localhost:5173}")
    private lateinit var corsUrl: String

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {

        http
            .authorizeHttpRequests { request ->
            request
                .requestMatchers(
                    "/api/auth/sign-up",
                    "/api/auth/sign-in",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()
                .anyRequest().authenticated()

        }
            .exceptionHandling {eh -> eh.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))}    // когда пользователь не аутентифицирован  401
//            Отключает CSRF-защиту (Cross-Site Request Forgery). По умолчанию Spring блокирует POST/PUT/DELETE запросы без CSRF-токена
            .csrf { csrf -> csrf.disable() }
//            CORS браузеру обращаться к моему API с другого домена, В Spring Boot это делается через бин UrlBasedCorsConfigurationSource
            .cors { cors -> cors.configurationSource(corsCustomConfigurationSource()) }
            .logout { logout -> logout
                .logoutUrl("/api/auth/sign-out")
                .addLogoutHandler(auditLogoutHandler)
                .logoutSuccessHandler(CustomHttpStatusReturningLogoutSuccessHandler())
                .invalidateHttpSession(true)
                .deleteCookies("SESSION") //tomcat использует название куки JSESSIONID, а spring session = SESSION
            }

        return http.build()
    }

    @Bean
//    Spring будет использовать этот бин для настройки CORS
    fun corsCustomConfigurationSource(): UrlBasedCorsConfigurationSource {
        val corsConfig = CorsConfiguration() //        Создаём объект, в котором будут храниться все правила CORS
        corsConfig.allowedOrigins = mutableListOf(corsUrl)
        corsConfig.allowedMethods = mutableListOf("GET", "POST", "DELETE", "PATCH")
        corsConfig.allowCredentials = true
        corsConfig.allowedHeaders = listOf("*") //Разрешаем любые заголовки в запросе (например, Authorization, Content-Type, X-Custom-Header).
        val source = UrlBasedCorsConfigurationSource() // Создаём объект, который будет сопоставлять URL-пути и CORS-настройк
        source.registerCorsConfiguration("/**", corsConfig) // Говорим: "для всех путей (/)** на сервере применяй эти CORS-настройки
        return source
    }

    @Bean
    fun authenticationManager(authConfig: AuthenticationConfiguration): AuthenticationManager {
        return authConfig.authenticationManager
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @Bean
    fun securityContextRepository(): SecurityContextRepository = HttpSessionSecurityContextRepository();
}