package org.example.cloudstorage.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.example.cloudstorage.security.dto.AuthClientDto
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val authenticationManager: AuthenticationManager,
    private val securityContextRepository: SecurityContextRepository,
) {
    fun authPerson(dto: AuthClientDto, request: HttpServletRequest, response: HttpServletResponse) {
        val authToken = UsernamePasswordAuthenticationToken(dto.username, dto.password)
        val authentication = authenticationManager.authenticate(authToken)
        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        val session = request.getSession(true) // создаем сессию
        securityContextRepository.saveContext(context, request, response)
        LOG.info("AUTH_SUCCESS: login=${dto.username} sessionId=${session.id}")
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(AuthService::class.java)
    }
}