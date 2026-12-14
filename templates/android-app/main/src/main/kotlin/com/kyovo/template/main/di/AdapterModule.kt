package com.kyovo.template.main.di

import android.content.Context
import com.kyovo.template.domain.port.secondary.AppIdentitySource
import com.kyovo.template.infrastructure.system.AndroidAppIdentitySource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdapterModule {
    @Provides
    @Singleton
    fun appIdentitySource(@ApplicationContext context: Context): AppIdentitySource {
        return AndroidAppIdentitySource(context)
    }
}
