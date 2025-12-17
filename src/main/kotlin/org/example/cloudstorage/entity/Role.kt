package org.example.cloudstorage.entity

import org.springframework.security.core.GrantedAuthority

enum class Role : GrantedAuthority {
    ADMIN,
    USER,
    GUEST;

    override fun getAuthority(): String {
        return name
    }
}