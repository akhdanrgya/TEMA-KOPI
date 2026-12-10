package com.tema.store.module_auth.di

import com.tema.store.module_auth.data.AddressRepository
import com.tema.store.module_auth.data.AuthRepository
import com.tema.store.module_auth.data.RemoteAddressRepository
import com.tema.store.module_auth.data.RemoteAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** M3: binding diarahkan ke implementasi Remote. Ganti ke Fake...Repository untuk mode tanpa server. */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds abstract fun bindAuthRepository(impl: RemoteAuthRepository): AuthRepository
    @Binds abstract fun bindAddressRepository(impl: RemoteAddressRepository): AddressRepository
}
