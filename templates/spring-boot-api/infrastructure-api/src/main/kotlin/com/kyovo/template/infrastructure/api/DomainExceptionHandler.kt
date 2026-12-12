package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.error.ConflictException
import com.kyovo.template.domain.model.error.DomainException
import com.kyovo.template.domain.model.error.InvalidValueException
import com.kyovo.template.domain.model.error.NotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class DomainExceptionHandler {
    @ExceptionHandler(DomainException::class)
    fun handle(exception: DomainException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(httpStatusOf(exception), exception.message.orEmpty())
    }

    private fun httpStatusOf(exception: DomainException): HttpStatus {
        return when (exception) {
            is InvalidValueException -> HttpStatus.BAD_REQUEST
            is NotFoundException -> HttpStatus.NOT_FOUND
            is ConflictException -> HttpStatus.CONFLICT
        }
    }
}
