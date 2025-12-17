package org.example.cloudstorage.services

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.example.cloudstorage.dto.AuthClientDto
import org.example.cloudstorage.dto.RegistrationPersonDto
import org.example.cloudstorage.dto.mapper.PersonMapper
import org.example.cloudstorage.entity.Person
import org.example.cloudstorage.entity.Role
import org.example.cloudstorage.repository.PersonRepository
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
import java.util.logging.Logger

@Service
class PersonService(
    val personRepository: PersonRepository,
    val passwordEncoder: PasswordEncoder,
    val personMapper: PersonMapper,
    val securityContextRepository: SecurityContextRepository,
//    val authenticationManager: AuthenticationManager
): UserDetailsService {

    @Autowired
    @Lazy //todo почему lazy ?
    lateinit var authenticationManager: AuthenticationManager


    override fun loadUserByUsername(login: String?): UserDetails {
//        todo кинуть кастомную оишбку или спринговую
        val person = personRepository.findByLogin(login!!) ?: throw UsernameNotFoundException(login)
        return User(person.login, person.password, person.roles)
    }

    @Transactional(readOnly = true)
    fun makeLogin(dto: AuthClientDto, request: HttpServletRequest, response: HttpServletResponse): Boolean {
        //todo рефакторинг в котлин стиле
        //todo добавить нормальную валидацию
        val person = personRepository.findByLogin(dto.login)
        val isValidPassword = passwordEncoder.matches(dto.password, person?.password)
        if (person != null && isValidPassword) {
            val authToken = UsernamePasswordAuthenticationToken(dto.login, dto.password)
            val authentication = authenticationManager.authenticate(authToken)
            val context = SecurityContextHolder.getContext();
            context.authentication = authentication
            request.getSession(true) // создаем сессию
            securityContextRepository.saveContext(context, request, response)
            LOG.info("Session created for login: ${person.login}")
            return true
        } else {
            //todo добавить адвейнс конролер, чтобы ловить ошибку + сделать ошибку кастомную
            throw RuntimeException("Login is not valid")
        }
    }

    @Transactional(readOnly = false)
    fun register(personDto: RegistrationPersonDto): Person {
        val existPerson = personRepository.findByLogin(personDto.login)

        if (existPerson != null) {
            //todo заменить на кастомную ошибку
            throw RuntimeException("login: ${existPerson.login} is already register")
        }

        val person = personMapper.toPerson(personDto)

        person.password = passwordEncoder.encode(person.password)
        person.roles += Role.USER

        return personRepository.save(person);
    }


    //todo используется ли ?
    private fun toGrantedAuthorityList(rolse: Set<Role>) : Collection<GrantedAuthority>  {
        return rolse.stream().map { role -> SimpleGrantedAuthority("ROLE_" + role.name) }.toList()
    }

    companion object {
        val LOG = Logger.getLogger(UserDetailsService::class.toString());
    }
}