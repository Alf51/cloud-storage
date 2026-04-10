package org.example.cloudstorage.api.controllers

import org.example.cloudstorage.storage.exceptions.*
import org.example.cloudstorage.usecases.exceptions.AuthFailException
import org.example.cloudstorage.usecases.exceptions.UserAlreadyExistsException
import org.example.cloudstorage.usecases.utils.validationts.ErrorValidatorMessage
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class GlobalControllerAdvice(
    val errorValidatorMessage: ErrorValidatorMessage
) {

    @ExceptionHandler(AuthFailException::class)
    fun handleAuthFailException(exception: AuthFailException): ResponseEntity<ErrorAnswer> {
        LOG.warn("AUTH_FAIL: login={}", exception.login)
        val errorAnswer = ErrorAnswer("Authentication failed")
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorAnswer)
    }

    @ExceptionHandler(UserAlreadyExistsException::class)
    fun handeUserAlreadyExistsException(exception: UserAlreadyExistsException): ResponseEntity<ErrorAnswer> {
        val message = "Login=${exception.login} is already exists"
        LOG.warn("Registration failed: $message")
        val errorAnswer = ErrorAnswer(message)
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorAnswer)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(exception: MethodArgumentNotValidException): ResponseEntity<ErrorAnswer> {
        val message = errorValidatorMessage.getErrorMessage(exception.bindingResult)
        LOG.warn("ARGUMENT_NOT_VALID: {}", message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorAnswer(message))
    }

    @ExceptionHandler(ParentNotExistedException::class)
    fun handleParentNotExistedException(exception: ParentNotExistedException): ResponseEntity<ErrorAnswer> {
        val message = exception.message ?: "parent directory not found"
        LOG.warn("PARENT_NOT_FOUND: '{}'", message)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorAnswer(message))
    }

    @ExceptionHandler(DataNotUniqueException::class)
    fun handleDataNotUniqueException(exception: DataNotUniqueException): ResponseEntity<ErrorAnswer> {
        val message = exception.message ?: "Data is not unique"
        LOG.warn("DATA_NOT_UNIQUE: '{}'", message)
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorAnswer(message))
    }

    @ExceptionHandler(DirectoryNotFoundException::class)
    fun handleDirectoryNotFoundException(exception: DirectoryNotFoundException): ResponseEntity<ErrorAnswer> {
        val message = exception.message ?: "Directory not not exist"
        LOG.warn("DIRECTORY_NOT_EXIST: '{}'", message)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorAnswer(message))
    }

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(exception: ResourceNotFoundException): ResponseEntity<ErrorAnswer> {
        val message = exception.message ?: "Resource not not exist"
        LOG.warn("RESOURCE NOT NOT FOUND: '{}'", message)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorAnswer(message))
    }

    @ExceptionHandler(InvalidResourceNameException::class)
    fun handleInvalidResourceNameException(exception: InvalidResourceNameException): ResponseEntity<ErrorAnswer> {
        val message = exception.message ?: "Invalid resource name"
        LOG.warn("INVALID RESOURCE NAME: '{}'", message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorAnswer(message))
    }

    data class ErrorAnswer(val message: String, val timestamp: Long? = System.currentTimeMillis()) {}

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(GlobalControllerAdvice::class.toString())
    }
}