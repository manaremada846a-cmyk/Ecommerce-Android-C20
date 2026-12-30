package com.route.ecommercec20.features.wishlist.domain.use_case

import com.route.ecommercec20.features.wishlist.domain.repo.WishlistRepo
import javax.inject.Inject

class GetWishlistUseCase @Inject constructor(private val repo: WishlistRepo) {
    suspend operator fun invoke() = repo.getWishlist()
}