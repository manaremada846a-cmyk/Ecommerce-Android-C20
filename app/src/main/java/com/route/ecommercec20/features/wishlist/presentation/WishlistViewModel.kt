package com.route.ecommercec20.features.wishlist.presentation

import androidx.lifecycle.viewModelScope
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.wishlist.domain.use_case.AddToWishlistUseCase
import com.route.ecommercec20.features.wishlist.domain.use_case.GetWishlistUseCase
import com.route.ecommercec20.features.wishlist.domain.use_case.RemoveFromWishlistUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WishlistState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val pendingIds: Set<String> = emptySet(),
) {
    val ids: Set<String> get() = products.mapTo(mutableSetOf()) { it.id }
}

sealed interface WishlistActions {
    data object NewSession : WishlistActions
    data object Load : WishlistActions
    data class Toggle(val product: Product) : WishlistActions
}

sealed interface WishlistEvents {
    data class ShowError(val error: AppError) : WishlistEvents
    data object SessionExpired : WishlistEvents
}

/** Shared by all screens so every heart icon stays in sync. */
@Singleton
class WishlistViewModel @Inject constructor(
    private val getWishlist: GetWishlistUseCase,
    private val addToWishlist: AddToWishlistUseCase,
    private val removeFromWishlist: RemoveFromWishlistUseCase,
) : BaseViewModel<WishlistState, WishlistActions, WishlistEvents>() {

    private var session = 0
    private var changes = 0

    override fun createState() = WishlistState()

    override fun doAction(action: WishlistActions) {
        when (action) {
            WishlistActions.NewSession -> {
                session++
                state.value = createState()
                load()
            }
            WishlistActions.Load -> load()
            is WishlistActions.Toggle -> toggle(action.product)
        }
    }

    private fun load() {
        if (state.value.isLoading) return
        state.update { it.copy(isLoading = true, error = null) }
        val startSession = session
        val startChanges = changes
        viewModelScope.launch {
            val result = getWishlist()
            if (startSession != session) return@launch
            state.update { it.copy(isLoading = false) }
            when (result) {
                is Results.Success -> {
                    // A toggle happened meanwhile, so this response may be stale
                    if (startChanges != changes || state.value.pendingIds.isNotEmpty()) return@launch
                    state.update { it.copy(products = result.data.orEmpty()) }
                }
                is Results.Fail -> {
                    state.update { it.copy(error = result.error) }
                    report(result.error)
                }
            }
        }
    }

    private fun toggle(product: Product) {
        val id = product.id
        if (id in state.value.pendingIds) return
        val wasSaved = id in state.value.ids
        val startSession = session
        changes++
        // Optimistic update, rolled back if the request fails
        setSaved(product, !wasSaved)
        state.update { it.copy(pendingIds = it.pendingIds + id) }
        viewModelScope.launch {
            val result = if (wasSaved) removeFromWishlist(id) else addToWishlist(id)
            if (startSession != session) return@launch
            changes++
            state.update { it.copy(pendingIds = it.pendingIds - id) }
            if (result is Results.Fail) {
                setSaved(product, wasSaved)
                report(result.error)
            }
        }
    }

    private fun setSaved(product: Product, saved: Boolean) = state.update { current ->
        val others = current.products.filterNot { it.id == product.id }
        current.copy(products = if (saved) others + product else others)
    }

    private fun report(error: AppError) = emitNavigation(
        if (error is AppError.UnauthorizedError) WishlistEvents.SessionExpired
        else WishlistEvents.ShowError(error)
    )
}