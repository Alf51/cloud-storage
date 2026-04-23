package org.example.cloudstorage.person.exceptions

class AuthFailException(val login: String?) : RuntimeException() {
}