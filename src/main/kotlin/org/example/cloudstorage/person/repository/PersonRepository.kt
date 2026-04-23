package org.example.cloudstorage.person.repository

import org.example.cloudstorage.person.entity.Person
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PersonRepository : JpaRepository<Person, Long> {
    fun findByLogin (login: String): Person?
}