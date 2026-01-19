package org.example.cloudstorage.usecases.exceptions

class UserAlreadyExistsException(val login: String) : RuntimeException() {
}