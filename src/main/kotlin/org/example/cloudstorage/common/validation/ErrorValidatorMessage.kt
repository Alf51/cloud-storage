package org.example.cloudstorage.common.validation

import org.springframework.stereotype.Component
import org.springframework.validation.BindingResult

@Component
class ErrorValidatorMessage {

    fun getErrorMessage(bindingResult: BindingResult): String {
        return bindingResult.fieldErrors.joinToString("; ") {
            "${it.field}: ${it.defaultMessage}"
        }
    }
}