package com.riezki.springboot.Springboot_Kotlin.validate

import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import org.springframework.stereotype.Component

@Component
class ValidationUtil(
    private val validator: Validator
) {

    fun validateEmail(email: String): Boolean {
        return Regex("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}\$").matches(email)
    }

    fun validatePassword(password: String): Boolean {
        return password.length >= 8
    }

    fun validate(any: Any) {
        val result = validator.validate(any)
        if (result.size != 0) {
            throw ConstraintViolationException(result)
        }
    }
}