package org.example.cloudstorage.config.security

import org.example.cloudstorage.services.PersonService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfiguration {

    @Bean
    //Spring автоматически использует этот, чтобы подменить дефолтную конфигурацию безопасности
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { request ->
            request
                .requestMatchers("/auth/login").permitAll()
                .requestMatchers("/auth/registration").permitAll()
                .anyRequest().authenticated()
        }
//            Отключает CSRF-защиту (Cross-Site Request Forgery). По умолчанию Spring блокирует POST/PUT/DELETE запросы без CSRF-токена
            .csrf { csrf -> csrf.disable() }
//            CORS браузеру обращаться к моему API с другого домена, В Spring Boot это делается через бин UrlBasedCorsConfigurationSource
            .cors { cors -> cors.configurationSource(corsCustomConfigurationSource()) }

        return http.build()
    }

    @Bean
//    Spring будет использовать этот бин для настройки CORS
    fun corsCustomConfigurationSource(): UrlBasedCorsConfigurationSource {
        val corsConfig = CorsConfiguration() //        Создаём объект, в котором будут храниться все правила CORS
        corsConfig.allowedOrigins = mutableListOf("http://localhost:5173")
        corsConfig.allowedMethods = mutableListOf("GET", "POST")
        corsConfig.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource() // Создаём объект, который будет сопоставлять URL-пути и CORS-настройк
        source.registerCorsConfiguration("/**", corsConfig) // Говорим: "для всех путей (/)** на сервере применяй эти CORS-настройки
        corsConfig.allowedHeaders = listOf("*") //Разрешаем любые заголовки в запросе (например, Authorization, Content-Type, X-Custom-Header).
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