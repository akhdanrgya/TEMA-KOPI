package com.tema.store.module_order.di

import com.tema.store.module_order.data.OrderRepository
import com.tema.store.module_order.data.RemoteOrderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class OrderModule {
    @Binds abstract fun bindOrderRepository(impl: RemoteOrderRepository): OrderRepository
}
