package com.kyovo.template.application.app

import com.kyovo.template.domain.model.app.AppIdentity
import com.kyovo.template.domain.port.primary.ReadAppIdentityUseCase
import com.kyovo.template.domain.port.secondary.AppIdentitySource

class ReadAppIdentityService(private val source: AppIdentitySource) : ReadAppIdentityUseCase {
    override fun execute(): AppIdentity {
        return source.identity()
    }
}
