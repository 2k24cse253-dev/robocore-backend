package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.HardwareCatalog
import com.example.data.local.RoboCoreDatabase
import com.example.data.model.CartLineItem
import com.example.data.model.OrderRecord
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.SortOption
import com.example.data.repository.StoreRepository
import com.example.util.isValidEmail
import com.example.util.isValidOptionalGstin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface NewsletterState {
    data object Idle : NewsletterState
    data object Invalid : NewsletterState
    data class Subscribed(val email: String) : NewsletterState
}

data class StoreUiState(
    val isCartReady: Boolean = false,
    val allProducts: List<Product> = HardwareCatalog.products,
    val filteredProducts: List<Product> = HardwareCatalog.products,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val sortOption: SortOption = SortOption.POPULAR,
    val cartItems: List<CartLineItem> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val orders: List<OrderRecord> = emptyList(),
    val shippingAddress: String = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS,
    val gstinInput: String = "",
    val showGstinError: Boolean = false,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
    val recentlyAddedProductIds: Set<String> = emptySet(),
    val newsletterState: NewsletterState = NewsletterState.Idle,
    val isPlacingOrder: Boolean = false
) {
    val cartItemCount: Int get() = cartItems.sumOf { it.quantity }
    val cartTotalInr: Int get() = cartItems.sumOf { it.lineTotalInr }
    val wishlistedProducts: List<Product> get() = allProducts.filter { it.id in wishlistIds }
}

private data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val sortOption: SortOption = SortOption.POPULAR
)

private data class CheckoutTransientState(
    val gstinInput: String? = null,
    val showGstinError: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val isPlacingOrder: Boolean = false
)

class StoreViewModel(private val repository: StoreRepository) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private val checkoutState = MutableStateFlow(CheckoutTransientState())
    private val recentlyAddedIds = MutableStateFlow<Set<String>>(emptySet())
    private val newsletterState = MutableStateFlow<NewsletterState>(NewsletterState.Idle)
    private val cartReady = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            cartReady.value = true
        }
    }

    private val catalogFlow = filterState.combine(recentlyAddedIds) { filter, added ->
        filter to added
    }

    private val persistedFlow = combine(
        repository.cartItems,
        repository.wishlistIds,
        repository.orders,
        repository.settings
    ) { cart, wishlist, orders, settings ->
        PersistedSnapshot(cart, wishlist, orders, settings.shippingAddress, settings.savedGstin, settings.newsletterEmail)
    }

    val uiState: StateFlow<StoreUiState> = combine(
        catalogFlow,
        persistedFlow,
        checkoutState,
        newsletterState,
        cartReady
    ) { (filter, added), persisted, checkout, newsletter, ready ->
        val filtered = applyFilterAndSort(
            products = repository.allProducts,
            query = filter.searchQuery,
            category = filter.selectedCategory,
            sort = filter.sortOption
        )
        val effectiveNewsletter = when {
            newsletter !is NewsletterState.Idle -> newsletter
            persisted.newsletterEmail.isNotBlank() -> NewsletterState.Subscribed(persisted.newsletterEmail)
            else -> NewsletterState.Idle
        }
        StoreUiState(
            isCartReady = ready,
            allProducts = repository.allProducts,
            filteredProducts = filtered,
            searchQuery = filter.searchQuery,
            selectedCategory = filter.selectedCategory,
            sortOption = filter.sortOption,
            cartItems = persisted.cartItems,
            wishlistIds = persisted.wishlistIds,
            orders = persisted.orders,
            shippingAddress = persisted.shippingAddress.ifBlank { HardwareCatalog.DEFAULT_SHIPPING_ADDRESS },
            gstinInput = checkout.gstinInput ?: persisted.savedGstin,
            showGstinError = checkout.showGstinError,
            selectedPaymentMethod = checkout.paymentMethod,
            recentlyAddedProductIds = added,
            newsletterState = effectiveNewsletter,
            isPlacingOrder = checkout.isPlacingOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoreUiState()
    )

    fun getProduct(productId: String): Product? = repository.getProduct(productId)

    fun observeOrder(orderId: String): Flow<OrderRecord?> = repository.observeOrder(orderId)

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelect(category: ProductCategory?) {
        filterState.update { current ->
            val next = if (current.selectedCategory == category) null else category
            current.copy(selectedCategory = next)
        }
    }

    fun onCategorySet(category: ProductCategory?) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun onResetFilters() {
        filterState.value = FilterState()
    }

    fun onSortOptionSelect(option: SortOption) {
        filterState.update { it.copy(sortOption = option) }
    }

    fun onAddToCart(productId: String, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(productId, quantity)
            recentlyAddedIds.update { it + productId }
            delay(950)
            recentlyAddedIds.update { it - productId }
        }
    }

    fun onIncrementCartItem(productId: String, currentQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, (currentQty + 1).coerceAtMost(99))
        }
    }

    fun onDecrementCartItem(productId: String, currentQty: Int) {
        viewModelScope.launch {
            if (currentQty <= 1) {
                repository.removeFromCart(productId)
            } else {
                repository.updateCartQuantity(productId, currentQty - 1)
            }
        }
    }

    fun onRemoveCartItem(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun onToggleWishlist(productId: String) {
        viewModelScope.launch {
            repository.toggleWishlist(productId)
        }
    }

    fun onUpdateShippingAddress(newAddress: String) {
        val cleaned = newAddress.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateShippingAddress(cleaned)
        }
    }

    fun onGstinChange(input: String) {
        val sanitized = input.uppercase().filter { it.isLetterOrDigit() }.take(15)
        checkoutState.update {
            it.copy(
                gstinInput = sanitized,
                showGstinError = false
            )
        }
    }

    fun onSelectPaymentMethod(method: PaymentMethod) {
        checkoutState.update { it.copy(paymentMethod = method) }
    }

    fun onPlaceOrder(onOrderCreated: (String) -> Unit) {
        val current = uiState.value
        if (current.cartItems.isEmpty() || current.isPlacingOrder) return
        if (!isValidOptionalGstin(current.gstinInput)) {
            checkoutState.update { it.copy(showGstinError = true) }
            return
        }
        checkoutState.update { it.copy(isPlacingOrder = true, showGstinError = false) }
        viewModelScope.launch {
            try {
                val order = repository.placeOrder(
                    items = current.cartItems,
                    shippingAddress = current.shippingAddress,
                    gstin = current.gstinInput,
                    paymentMethod = current.selectedPaymentMethod
                )
                onOrderCreated(order.orderId)
            } finally {
                checkoutState.update { it.copy(isPlacingOrder = false) }
            }
        }
    }

    fun onSubscribeNewsletter(rawEmail: String) {
        val cleaned = rawEmail.trim()
        if (!isValidEmail(cleaned)) {
            newsletterState.value = NewsletterState.Invalid
            return
        }
        viewModelScope.launch {
            repository.saveNewsletterEmail(cleaned)
            newsletterState.value = NewsletterState.Subscribed(cleaned)
        }
    }

    fun onResetNewsletterError() {
        if (newsletterState.value is NewsletterState.Invalid) {
            newsletterState.value = NewsletterState.Idle
        }
    }

    private fun applyFilterAndSort(
        products: List<Product>,
        query: String,
        category: ProductCategory?,
        sort: SortOption
    ): List<Product> {
        val q = query.trim().lowercase()
        val matched = products.filter { product ->
            val matchesCategory = category == null || product.category == category
            val matchesQuery = q.isEmpty() ||
                product.titleFull.lowercase().contains(q) ||
                product.titleMobile.lowercase().contains(q) ||
                product.sku.lowercase().contains(q) ||
                product.category.id.contains(q) ||
                product.category.labelExpanded.lowercase().contains(q) ||
                product.chipsExpanded.any { it.lowercase().contains(q) } ||
                product.summaryExpanded.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
        return when (sort) {
            SortOption.POPULAR -> matched
            SortOption.PRICE_LOW_TO_HIGH -> matched.sortedBy { it.priceInr }
            SortOption.PRICE_HIGH_TO_LOW -> matched.sortedByDescending { it.priceInr }
            SortOption.RATING -> matched.sortedByDescending { it.rating }
        }
    }

    private data class PersistedSnapshot(
        val cartItems: List<CartLineItem>,
        val wishlistIds: Set<String>,
        val orders: List<OrderRecord>,
        val shippingAddress: String,
        val savedGstin: String,
        val newsletterEmail: String
    )

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val dao = RoboCoreDatabase.getInstance(appContext).roboCoreDao()
                    return StoreViewModel(StoreRepository(dao)) as T
                }
            }
        }
    }
}
