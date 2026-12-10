package com.tema.store.module_cart.di

import com.tema.store.module_cart.data.CartRepository
import com.tema.store.module_cart.data.RemoteCartRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CartModule {
    @Binds abstract fun bindCartRepository(impl: RemoteCartRepository): CartRepository
}
