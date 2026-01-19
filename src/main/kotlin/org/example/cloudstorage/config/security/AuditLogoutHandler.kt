package org.example.cloudstorage.config.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.logout.LogoutHandler
import org.springframework.stereotype.Component

@Component
class AuditLogoutHandler : LogoutHandler {

    override fun logout(request: HttpServletRequest?, response: HttpServletResponse?, authentication: Authentication?) {
        if (authentication is AnonymousAuthenticationToken || authentication == null) {
            return
        }

        val name = authentication.name
        val sessionId = request?.getSession(false)?.id
        val reason = LogoutReason.MANUAL

        LOG.info("Logout: login=$name sessionId=$sessionId reason=$reason")
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(AuditLogoutHandler::class.java)
    }
}