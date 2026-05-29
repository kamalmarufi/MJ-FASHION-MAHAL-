package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FashionViewModel(private val repository: FashionRepository) : ViewModel() {

    // --- State Observables from DB ---
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.wishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI Filters and Selection ---
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // --- AI Outfit Recommendation State ---
    private val _aiRecommendationResult = MutableStateFlow("")
    val aiRecommendationResult: StateFlow<String> = _aiRecommendationResult.asStateFlow()

    private val _aiRecommendationLoading = MutableStateFlow(false)
    val aiRecommendationLoading: StateFlow<Boolean> = _aiRecommendationLoading.asStateFlow()

    // --- User Profile (In-Memory Persistence) ---
    private val _customerName = MutableStateFlow("Lord Kamal Marofi")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _customerEmail = MutableStateFlow("kamalmarofi0786@gmail.com")
    val customerEmail: StateFlow<String> = _customerEmail.asStateFlow()

    private val _customerPhone = MutableStateFlow("+91 98765 43210")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _customerAddress = MutableStateFlow("Avenue Montaigne Suite 77, Paris / Royal Palace, New Delhi")
    val customerAddress: StateFlow<String> = _customerAddress.asStateFlow()

    private val _pushNotificationsEnabled = MutableStateFlow(true)
    val pushNotificationsEnabled: StateFlow<Boolean> = _pushNotificationsEnabled.asStateFlow()

    init {
        // Automatically seed products if DB is empty
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // --- Derived UI Lists ---
    val filteredProducts: StateFlow<List<Product>> = combine(
        allProducts, selectedCategory, searchQuery
    ) { products, category, query ->
        products.filter { product ->
            val matchesCategory = category == "All" || product.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isEmpty() || product.name.contains(query, ignoreCase = true) || 
                               product.brand.contains(query, ignoreCase = true) || product.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Grouping products for easy cart display
    val cartProducts: StateFlow<List<CartProduct>> = combine(
        cartItems, allProducts
    ) { cartItemsList, productsList ->
        cartItemsList.mapNotNull { cartItem ->
            val product = productsList.find { it.id == cartItem.productId }
            if (product != null) {
                CartProduct(cartItem, product)
            } else {
                null
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistDetails: StateFlow<List<Product>> = combine(
        wishlistItems, allProducts
    ) { wishlistItemsList, productsList ->
        wishlistItemsList.mapNotNull { wishItem ->
            productsList.find { it.id == wishItem.productId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pricing calculation
    val cartSubtotal: StateFlow<Double> = cartProducts.map { items ->
        items.sumOf { it.product.price * it.cartItem.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTax: StateFlow<Double> = cartSubtotal.map { subtotal ->
        subtotal * 0.05 // 5% luxury goods tax
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, cartTax) { subtotal, tax ->
        if (subtotal > 0) subtotal + tax + 25.0 // $25 global white-glove shipping
        else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // --- Actions ---
    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
    }

    // --- Product Management (Admin) ---
    fun uploadProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    // --- Cart Actions ---
    fun addProductToCart(product: Product, size: String, color: String) {
        viewModelScope.launch {
            repository.addToCart(product.id, size, color)
        }
    }

    fun incrementCartItem(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.incrementCart(cartItemId, quantity)
        }
    }

    fun decrementCartItem(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.decrementCart(cartItemId, quantity)
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
        }
    }

    // --- Wishlist Actions ---
    fun toggleProductWishlist(product: Product) {
        viewModelScope.launch {
            repository.toggleWishlist(product.id)
        }
    }

    fun isWishlisted(productId: Int): Flow<Boolean> {
        return repository.isProductInWishlist(productId)
    }

    // --- Checkout & Orders ---
    fun placeOrder(address: String, phone: String, paymentMethod: String) {
        viewModelScope.launch {
            val total = cartTotal.value
            val itemsList = cartProducts.value
            val summaryText = itemsList.joinToString(", ") { 
                "${it.product.name} x${it.cartItem.quantity} (${it.cartItem.selectedSize} / ${it.cartItem.selectedColor})"
            }
            repository.placeOrder(
                customerName = _customerName.value,
                address = address,
                phone = phone,
                paymentMethod = paymentMethod,
                totalAmount = total,
                summary = summaryText
            )
        }
    }

    fun updateOrderStatus(orderId: Int, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun cancelOrder(orderId: Int) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    // --- Profile Editing ---
    fun updateProfile(name: String, email: String, phone: String, address: String) {
        _customerName.value = name
        _customerEmail.value = email
        _customerPhone.value = phone
        _customerAddress.value = address
    }

    fun toggleNotifications() {
        _pushNotificationsEnabled.value = !_pushNotificationsEnabled.value
    }

    // --- Gemini Outfit Advisor Logic ---
    fun getAIOutfitSuggestion(prompt: String) {
        viewModelScope.launch {
            _aiRecommendationLoading.value = true
            _aiRecommendationResult.value = ""
            val rawStyleResult = GeminiClient.getOutfitRecommendation(prompt)
            _aiRecommendationResult.value = rawStyleResult
            _aiRecommendationLoading.value = false
        }
    }
}

// Wrapper class helper for cart display combining product and details
data class CartProduct(
    val cartItem: CartItem,
    val product: Product
)

class FashionViewModelFactory(private val repository: FashionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FashionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FashionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
