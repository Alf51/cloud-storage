package org.example.cloudstorage.security.dto

import org.example.cloudstorage.person.entity.Role
import java.io.Serializable

class PersonDto(
    var id: Long,
    var login: String?,
    var name: String,
    var password: String?,
    var roles: Set<Role>,
) : Serializable