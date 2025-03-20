package com.riezki.springboot.Springboot_Kotlin.controller

import com.riezki.springboot.Springboot_Kotlin.error.NotFoundException
import com.riezki.springboot.Springboot_Kotlin.error.UnauthorizedException
import com.riezki.springboot.Springboot_Kotlin.model.WebResponse
import jakarta.validation.ConstraintViolationException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ErrorController {

    @ExceptionHandler(value = [ConstraintViolationException::class])
    fun validationHandler(e: ConstraintViolationException) : WebResponse<String> {
        return WebResponse(
            code = 400,
            status = "Bad Request",
            data = e.message ?: "Validation Error"
        )
    }

    @ExceptionHandler(value = [NotFoundException::class])
    fun notFoundHandler(e: NotFoundException) : WebResponse<String> {
        return WebResponse(
            code = 404,
            status = "Not Found",
            data = "Data Not Found"
        )
    }

    @ExceptionHandler(value = [UnauthorizedException::class])
    fun unauthorizedHandler(e: UnauthorizedException) : WebResponse<String> {
        return WebResponse(
            code = 401,
            status = "Unauthorized",
            data = "Please put your API Key"
        )
    }
}