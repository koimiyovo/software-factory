package com.kyovo.template.domain.model.error

sealed class DomainException(message: String) : RuntimeException(message)
