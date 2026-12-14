package com.kyovo.template.domain.model.app

@JvmInline
value class AppVersion private constructor(val value: String) {
    init {
        if (value.isBlank()) {
            throw BlankAppVersionException()
        }
    }

    companion object {
        operator fun invoke(raw: String): AppVersion {
            return AppVersion(raw.trim())
        }
    }
}
