package org.example.cloudstorage.repository

import org.example.cloudstorage.entity.Person
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PersonRepository : JpaRepository<Person, Long> {
    fun findByLogin (login: String): Person?
}