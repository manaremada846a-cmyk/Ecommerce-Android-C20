package com.route.ecommercec20.features.wishlist.data.models

import com.google.gson.annotations.SerializedName

data class AddToWishlistRequest(@SerializedName("productId") val productId: String)

data class WishlistActionResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String?,
)