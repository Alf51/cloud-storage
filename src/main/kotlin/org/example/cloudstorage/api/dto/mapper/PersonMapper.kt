package org.example.cloudstorage.api.dto.mapper

import org.example.cloudstorage.api.dto.AuthClientDto
import org.example.cloudstorage.api.dto.PersonDto
import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.persistence.entity.Person
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
interface PersonMapper {
    @Mapping(source = "username", target = "login")
    fun toPerson(personDto: RegistrationPersonRequestDto): Person

    fun toPersonDto(person: Person): PersonDto

    @Mapping(source = "login", target = "username")
    fun toRegistrationPersonResponseDto(person: Person): RegistrationPersonResponseDto

    fun toAuthClientDto(dto: RegistrationPersonRequestDto): AuthClientDto
}