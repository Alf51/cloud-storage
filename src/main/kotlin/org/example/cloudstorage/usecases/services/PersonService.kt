package org.example.cloudstorage.usecases.services

import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.api.dto.mapper.PersonMapper
import org.example.cloudstorage.persistence.entity.Role
import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.secirity.PersonDetails
import org.example.cloudstorage.usecases.exceptions.UserAlreadyExistsException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PersonService(
    private val personRepository: PersonRepository,
    private val passwordEncoder: PasswordEncoder,
    private val personMapper: PersonMapper,
) : UserDetailsService {

    @Transactional(readOnly = true)
    override fun loadUserByUsername(login: String?): UserDetails {
        val existedLogin = login ?: throw UsernameNotFoundException("Login can't be null")
        val person = personRepository.findByLogin(existedLogin) ?: throw UsernameNotFoundException("Login=${login} not found")
        return PersonDetails(personMapper.toPersonDto(person))
    }

    fun getCurrentUserId(): Long {
        val authentication = SecurityContextHolder.getContext().authentication

        if (authentication != null && authentication.principal is PersonDetails) {
            val personDetails = authentication.principal as PersonDetails
            return personDetails.person.id
        }
        throw IllegalStateException("Person is not authenticated")
    }

    @Transactional(readOnly = false)
    fun register(personDto: RegistrationPersonRequestDto): RegistrationPersonResponseDto {
        val existPerson = personRepository.findByLogin(personDto.username)

        if (existPerson != null) {
            throw UserAlreadyExistsException(personDto.username)
        }

        val person = personMapper.toPerson(personDto)
        person.password = passwordEncoder.encode(person.password)
        person.roles += Role.USER
        val savedPerson = personRepository.save(person)

        LOG.info("REGISTER_SUCCESS: login=${savedPerson.login}")
        return personMapper.toRegistrationPersonResponseDto(person)
    }

    fun getLogin(): String {
        return SecurityContextHolder.getContext().authentication.name
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(PersonService::class.java);
    }
}