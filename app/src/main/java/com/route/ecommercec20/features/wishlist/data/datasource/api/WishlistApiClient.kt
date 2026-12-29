package com.route.ecommercec20.features.wishlist.data.datasource.api

import com.route.ecommercec20.features.commerce.data.models.ProductsResponse
import com.route.ecommercec20.features.wishlist.data.models.AddToWishlistRequest
import com.route.ecommercec20.features.wishlist.data.models.WishlistActionResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface WishlistApiClient {
    @GET("/api/v1/wishlist")
    suspend fun getWishlist(): ProductsResponse

    @POST("/api/v1/wishlist")
    suspend fun add(@Body request: AddToWishlistRequest): WishlistActionResponse

    @DELETE("/api/v1/wishlist/{id}")
    suspend fun remove(@Path("id") productId: String): WishlistActionResponse
}