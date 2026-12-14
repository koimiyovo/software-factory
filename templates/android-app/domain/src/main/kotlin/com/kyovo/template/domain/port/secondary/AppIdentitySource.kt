package com.kyovo.template.domain.port.secondary

import com.kyovo.template.domain.model.app.AppIdentity

fun interface AppIdentitySource {
    fun identity(): AppIdentity
}
