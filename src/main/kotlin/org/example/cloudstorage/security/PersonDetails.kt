package org.example.cloudstorage.security

import org.example.cloudstorage.security.dto.PersonDto
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.io.Serializable


class PersonDetails(val person: PersonDto) : UserDetails, Serializable {
    override fun getAuthorities(): Collection<GrantedAuthority> {
        return person.roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
    }

    override fun getPassword(): String = person.password ?: throw IllegalStateException("Password is null")

    override fun getUsername(): String = person.login ?: throw IllegalStateException("Login is null")

    override fun isAccountNonExpired() = true
    override fun isAccountNonLocked() = true
    override fun isCredentialsNonExpired() = true
    override fun isEnabled() = true
}