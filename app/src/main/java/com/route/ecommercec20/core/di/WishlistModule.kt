package com.route.ecommercec20.core.di

import com.route.ecommercec20.features.wishlist.data.datasource.api.WishlistApiClient
import com.route.ecommercec20.features.wishlist.data.repo.WishlistRepoImpl
import com.route.ecommercec20.features.wishlist.domain.repo.WishlistRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class WishlistModule {
    @Binds
    abstract fun bindWishlistRepo(impl: WishlistRepoImpl): WishlistRepo

    companion object {
        @Provides
        fun provideWishlistApi(retrofit: Retrofit): WishlistApiClient =
            retrofit.create(WishlistApiClient::class.java)
    }
}