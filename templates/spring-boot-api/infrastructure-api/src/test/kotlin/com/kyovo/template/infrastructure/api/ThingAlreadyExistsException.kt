package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.error.ConflictException

class ThingAlreadyExistsException : ConflictException("Thing 42 already exists.")
