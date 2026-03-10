package org.example.cloudstorage.usecases.services

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.example.cloudstorage.api.dto.AuthClientDto
import org.example.cloudstorage.api.dto.RegistrationPersonRequestDto
import org.example.cloudstorage.api.dto.RegistrationPersonResponseDto
import org.example.cloudstorage.api.dto.mapper.PersonMapper
import org.example.cloudstorage.persistence.entity.Role
import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.usecases.exceptions.AuthFailException
import org.example.cloudstorage.usecases.exceptions.UserAlreadyExistsException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.context.annotation.Lazy
import org.springframework.security.web.context.SecurityContextRepository

@Service
class PersonService(
    private val personRepository: PersonRepository,
    private val passwordEncoder: PasswordEncoder,
    private val personMapper: PersonMapper,
    private val securityContextRepository: SecurityContextRepository,
//    val authenticationManager: AuthenticationManager
): UserDetailsService {

    @Autowired
    @Lazy //todo почему lazy ?
    private lateinit var authenticationManager: AuthenticationManager


    override fun loadUserByUsername(login: String?): UserDetails {
//        todo кинуть кастомную оишбку или спринговую. А надо ли кастомноу ? А нужно ли ловить любую из этих ошибок ?
        val person = personRepository.findByLogin(login!!) ?: throw UsernameNotFoundException(login)
        return User(person.login, person.password, person.roles)
    }

    fun getLogin(): String {
        return SecurityContextHolder.getContext().authentication.name
    }

    //todo тупо, либо сделать общий с логином и id, либо доставть из сессии
    fun getUserId(): Long {
        return personRepository.findByLogin(getLogin())?.id!!
    }

    @Transactional(readOnly = true)
    fun makeLogin(dto: AuthClientDto, request: HttpServletRequest, response: HttpServletResponse): Boolean {
        //todo рефакторинг в котлин стиле
        //todo добавить нормальную валидацию
        val person = personRepository.findByLogin(dto.username)
        val isValidPassword = passwordEncoder.matches(dto.password, person?.password)
        if (person != null && isValidPassword) {
            val authToken = UsernamePasswordAuthenticationToken(dto.username, dto.password)
            val authentication = authenticationManager.authenticate(authToken)
            val context = SecurityContextHolder.getContext();
            context.authentication = authentication
            val session = request.getSession(true) // создаем сессию
            //todo мб вынести сохранение контеста в контродел, ниже валидации бесопасности, чтобы лоигкуи не мешать
            securityContextRepository.saveContext(context, request, response)
            LOG.info("AUTH_SUCCESS: login=${dto.username} sessionId=${session.id}")
            return true
        } else {
            throw AuthFailException(dto.username)
        }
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

    //todo используется ли ?
    private fun toGrantedAuthorityList(rolse: Set<Role>) : Collection<GrantedAuthority>  {
        return rolse.stream().map { role -> SimpleGrantedAuthority("ROLE_" + role.name) }.toList()
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(UserDetailsService::class.toString());
    }
}