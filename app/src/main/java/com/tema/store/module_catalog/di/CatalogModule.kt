package com.tema.store.module_catalog.di

import com.tema.store.module_catalog.data.ProductRepository
import com.tema.store.module_catalog.data.RemoteProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CatalogModule {
    @Binds abstract fun bindProductRepository(impl: RemoteProductRepository): ProductRepository
}
