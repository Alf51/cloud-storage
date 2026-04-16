package org.example.cloudstorage.api.dto

import org.example.cloudstorage.persistence.entity.Role
import java.io.Serializable

class PersonDto(
    var id: Long,
    var login: String?,
    var name: String,
    var password: String?,
    var roles: Set<Role>,
) : Serializable