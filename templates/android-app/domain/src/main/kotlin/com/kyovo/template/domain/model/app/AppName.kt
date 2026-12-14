package com.kyovo.template.domain.model.app

@JvmInline
value class AppName private constructor(val value: String) {
    init {
        if (value.isBlank()) {
            throw BlankAppNameException()
        }
    }

    companion object {
        operator fun invoke(raw: String): AppName {
            return AppName(raw.trim())
        }
    }
}
