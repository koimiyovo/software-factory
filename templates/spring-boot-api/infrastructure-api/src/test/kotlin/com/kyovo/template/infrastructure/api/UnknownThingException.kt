package com.kyovo.template.infrastructure.api

import com.kyovo.template.domain.model.error.NotFoundException

class UnknownThingException : NotFoundException("Thing 42 does not exist.")
