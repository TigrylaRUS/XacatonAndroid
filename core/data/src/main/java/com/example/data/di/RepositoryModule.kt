package com.example.data.di

import com.example.data.repository.AuthorizationRepositoryImpl
import com.example.data.repository.GameRepositoryImpl
import com.example.domain.repository.AuthorizationRepository
import com.example.domain.repository.GameRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthorizationRepository(
        impl: AuthorizationRepositoryImpl
    ): AuthorizationRepository

    @Binds
    @Singleton
    abstract fun bindGameRepository(
        impl: GameRepositoryImpl
    ): GameRepository
}