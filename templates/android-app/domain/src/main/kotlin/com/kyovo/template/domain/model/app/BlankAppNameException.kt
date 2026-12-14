package com.kyovo.template.domain.model.app

import com.kyovo.template.domain.model.error.InvalidValueException

class BlankAppNameException : InvalidValueException("The app name must not be blank.")
