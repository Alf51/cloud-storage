package org.example.cloudstorage.usecases.exceptions

class AuthFailException(val login: String?) : RuntimeException() {
}