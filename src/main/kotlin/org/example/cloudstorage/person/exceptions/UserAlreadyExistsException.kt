package org.example.cloudstorage.person.exceptions

class UserAlreadyExistsException(val login: String) : RuntimeException() {
}