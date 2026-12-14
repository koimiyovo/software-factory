package com.kyovo.template.domain.model.app

import com.kyovo.template.domain.model.error.InvalidValueException

class BlankAppVersionException : InvalidValueException("The app version must not be blank.")
