package com.kyovo.template.domain.port.primary

import com.kyovo.template.domain.model.app.AppIdentity

fun interface ReadAppIdentityUseCase {
    fun execute(): AppIdentity
}
