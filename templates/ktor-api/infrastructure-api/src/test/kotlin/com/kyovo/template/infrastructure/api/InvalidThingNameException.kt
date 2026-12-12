package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.error.InvalidValueException

class InvalidThingNameException : InvalidValueException("A thing name cannot be blank.")
