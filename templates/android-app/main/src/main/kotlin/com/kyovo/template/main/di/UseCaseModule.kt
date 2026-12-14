package com.kyovo.template.main.di

import com.kyovo.template.application.app.ReadAppIdentityService
import com.kyovo.template.domain.port.primary.ReadAppIdentityUseCase
import com.kyovo.template.domain.port.secondary.AppIdentitySource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun readAppIdentity(source: AppIdentitySource): ReadAppIdentityUseCase {
        return ReadAppIdentityService(source)
    }
}
