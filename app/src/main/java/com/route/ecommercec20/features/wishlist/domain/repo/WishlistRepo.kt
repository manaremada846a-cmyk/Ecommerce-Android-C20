package com.route.ecommercec20.features.wishlist.domain.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Product

interface WishlistRepo {
    suspend fun getWishlist(): Results<List<Product>>
    suspend fun add(productId: String): Results<Unit>
    suspend fun remove(productId: String): Results<Unit>
}