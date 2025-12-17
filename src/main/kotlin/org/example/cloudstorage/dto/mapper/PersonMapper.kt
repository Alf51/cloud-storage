package org.example.cloudstorage.dto.mapper

import org.example.cloudstorage.dto.RegistrationPersonDto
import org.example.cloudstorage.entity.Person
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
interface PersonMapper {

    fun toPerson(personDto: RegistrationPersonDto): Person
}