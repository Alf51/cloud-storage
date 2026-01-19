package org.example.cloudstorage.config.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler

class CustomHttpStatusReturningLogoutSuccessHandler : HttpStatusReturningLogoutSuccessHandler() {
    override fun onLogoutSuccess(
        request: HttpServletRequest?,
        response: HttpServletResponse?,
        authentication: Authentication?
    ) {
        response?.status = if (authentication is AnonymousAuthenticationToken || authentication == null) {
            HttpStatus.UNAUTHORIZED.value()
        } else {
            HttpStatus.NO_CONTENT.value()
        }
    }
}