package com.route.ecommercec20.features.wishlist.data.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.features.commerce.data.mapper.toProducts
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.wishlist.data.datasource.api.WishlistApiClient
import com.route.ecommercec20.features.wishlist.data.models.AddToWishlistRequest
import com.route.ecommercec20.features.wishlist.domain.repo.WishlistRepo
import javax.inject.Inject

class WishlistRepoImpl @Inject constructor(private val api: WishlistApiClient) : WishlistRepo {
    override suspend fun getWishlist(): Results<List<Product>> = safeCall {
        Results.Success(api.getWishlist().toProducts())
    }

    override suspend fun add(productId: String): Results<Unit> = safeCall {
        api.add(AddToWishlistRequest(productId))
        Results.Success(Unit)
    }

    override suspend fun remove(productId: String): Results<Unit> = safeCall {
        api.remove(productId)
        Results.Success(Unit)
    }
}