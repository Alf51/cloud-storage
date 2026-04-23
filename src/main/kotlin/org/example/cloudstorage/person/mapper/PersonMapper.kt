package org.example.cloudstorage.person.mapper

import org.example.cloudstorage.security.dto.AuthClientDto
import org.example.cloudstorage.security.dto.PersonDto
import org.example.cloudstorage.security.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.security.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.person.entity.Person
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