package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class FashionRepository(private val fashionDao: FashionDao) {

    // Streams of data
    val allProducts: Flow<List<Product>> = fashionDao.getAllProducts()
    val cartItems: Flow<List<CartItem>> = fashionDao.getCartItems()
    val wishlistItems: Flow<List<WishlistItem>> = fashionDao.getWishlistItems()
    val allOrders: Flow<List<Order>> = fashionDao.getAllOrders()

    // Seeds the database with premium, editorial products if database is empty
    suspend fun seedDatabaseIfEmpty() {
        val count = allProducts.first().size
        if (count == 0) {
            val defaultProducts = listOf(
                // Men
                Product(
                    name = "Royal Velvet Peak-Tuxedo",
                    brand = "MJ L'EMPIRE",
                    description = "Indulge in pure sartorial refinement. Tailored with premium royal black velvet, this tuxedo features contrasting silk-satin peak lapels, structure shoulder lines, and a slim modern silhouette fit for elite galas.",
                    price = 1450.00,
                    originalPrice = 1850.00,
                    category = "Men",
                    imageUrl = "https://images.unsplash.com/photo-1617137968427-85924c800a22?auto=format&fit=crop&q=80&w=600",
                    sizes = "S,M,L,XL",
                    colors = "Sartorial Black,Royal Navy",
                    rating = 4.9,
                    reviewsCount = 42,
                    isFeatured = true,
                    isRecommended = true,
                    isReel = true,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-fashion-model-in-elegant-black-suit-41885-large.mp4"
                ),
                Product(
                    name = "Regent Mulberry Silk Shirt",
                    brand = "MJ SARTORIAL",
                    description = "Crafted from finest hand-woven Mulberry silk with a subtle jacquard emblem pattern. Highly breathable, ultra soft drape, elegant high cuff collars, and custom gold-engraved buttons.",
                    price = 420.00,
                    originalPrice = 420.00,
                    category = "Men",
                    imageUrl = "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&q=80&w=600",
                    sizes = "M,L,XL",
                    colors = "Champagne Gold,Oyster White,Midnight Black",
                    rating = 4.7,
                    reviewsCount = 19,
                    isFeatured = false,
                    isRecommended = true
                ),
                Product(
                    name = "Milanese Cashmere Knit Overshirt",
                    brand = "MJ ESSENTIALS",
                    description = "Fine Italian grade cashmere blended with pristine merino wool. Double-front pockets with customized horn buttons. The ultimate layering piece for high-society travel.",
                    price = 680.00,
                    originalPrice = 850.00,
                    category = "Men",
                    imageUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&q=80&w=600",
                    sizes = "S,M,L",
                    colors = "Camel Sand,Stone Gray",
                    rating = 4.8,
                    reviewsCount = 28,
                    isFeatured = true
                ),

                // Women
                Product(
                    name = "Amalfi Silk Slip Gown",
                    brand = "MJ HAUTE COUTURE",
                    description = "An ethereal presence inspired by Amalfi coast sunset. Designed in heavy sand-washed emerald silk crepe that drapes liquid-like over the frame. Finished with delicate hand-placed 18K gold chain shoulder straps.",
                    price = 1100.00,
                    originalPrice = 1500.00,
                    category = "Women",
                    imageUrl = "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?auto=format&fit=crop&q=80&w=600",
                    sizes = "XS,S,M,L",
                    colors = "Emerald Green,Sunset Crimson,Onyx Noir",
                    rating = 5.0,
                    reviewsCount = 57,
                    isFeatured = true,
                    isRecommended = true,
                    isReel = true,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-woman-posing-beautifully-in-a-luxury-silk-red-dress-41130-large.mp4"
                ),
                Product(
                    name = "Parisian Tweed Empress Blazer",
                    brand = "MJ COUTURE",
                    description = "Woven with gold-metallic lurex fibers and pristine custom wool. Structured military shoulders, raw-fringe edges, and monogrammed brass double-breasted buttons.",
                    price = 850.00,
                    originalPrice = 850.00,
                    category = "Women",
                    imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&q=80&w=600",
                    sizes = "XS,S,M,L",
                    colors = "Empress Cream,Midnight Gold",
                    rating = 4.6,
                    reviewsCount = 14,
                    isFeatured = false,
                    isRecommended = true
                ),
                Product(
                    name = "Capri Pleated Backless Jumpsuit",
                    brand = "MJ LUXE",
                    description = "Constructed from high-twist heavy satin georgette. Dramatic column leg and micro-pleating throughout the bodice. Open back with gold ring clasp detailing.",
                    price = 720.00,
                    originalPrice = 900.00,
                    category = "Women",
                    imageUrl = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&q=80&w=600",
                    sizes = "S,M,L",
                    colors = "Alabaster White,Capri Coral",
                    rating = 4.8,
                    reviewsCount = 31,
                    isFeatured = true
                ),

                // Kids
                Product(
                    name = "Sovereign Mini Tweed Blazer",
                    brand = "MJ PETTITE",
                    description = "Exquisite scaled miniature tweed jacket. Hand-crotched collar lining and safe luxury brass crest buttons. Coordinates beautifully with our adult Empress line.",
                    price = 320.00,
                    originalPrice = 420.00,
                    category = "Kids",
                    imageUrl = "https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&q=80&w=600",
                    sizes = "3Y,4Y,5Y,6Y",
                    colors = "Signature Cream,Royal Navy",
                    rating = 4.9,
                    reviewsCount = 11,
                    isFeatured = false,
                    isRecommended = false
                ),
                Product(
                    name = "Prestige Baby Cashmere Romper",
                    brand = "MJ INFANTS",
                    description = "Indulgently soft 100% fine grade Mongolian cashmere. Knitted with ultra-soft seams to soothe infant skin while maintaining cozy insulation.",
                    price = 220.00,
                    originalPrice = 220.00,
                    category = "Kids",
                    imageUrl = "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?auto=format&fit=crop&q=80&w=600",
                    sizes = "3M,6M,12M",
                    colors = "Milky Beige,Powder Pink,Placid Blue",
                    rating = 5.0,
                    reviewsCount = 8,
                    isFeatured = true,
                    isRecommended = true
                ),

                // Shoes
                Product(
                    name = "Sartorial Gold-Monogram Loafers",
                    brand = "MJ CALZATURA",
                    description = "Handcrafted in Florence, Italy from pristine full-grain calf leather. Features comfortable memory-foam leather insoles and our iconic 24K gold-plated MJ monogram equestrian buckle.",
                    price = 580.00,
                    originalPrice = 680.00,
                    category = "Shoes",
                    imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&q=80&w=600",
                    sizes = "40,41,42,43,44",
                    colors = "Nero Black,Castagna Brown",
                    rating = 4.9,
                    reviewsCount = 67,
                    isFeatured = true,
                    isRecommended = true,
                    isReel = true,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-tying-the-laces-of-classic-brown-shoes-40292-large.mp4"
                ),
                Product(
                    name = "Luminara Crystal Satin Stiletto",
                    brand = "MJ VALENTINE",
                    description = "Exquisite satin canvas pointed-toe pumps on a sculpted 100mm gold-accented stiletto heel. Embellished with custom Swarovski crystal spirals on the supportive ankle cuff.",
                    price = 850.00,
                    originalPrice = 1100.00,
                    category = "Shoes",
                    imageUrl = "https://images.unsplash.com/photo-1535043934128-cf0b28d52f95?auto=format&fit=crop&q=80&w=600",
                    sizes = "36,37,38,39,40",
                    colors = "Gold Satin,Classic Noir",
                    rating = 5.0,
                    reviewsCount = 23,
                    isFeatured = true,
                    isRecommended = false
                ),

                // Accessories
                Product(
                    name = "Emperor Chronograph Gold Watch",
                    brand = "MJ ET CROWN",
                    description = "A masterpiece of timekeeping. Solid 18K yellow gold-plated surgical steel frame, scratch-resistant sapphire crystal lens, custom embossed Roman numeral face, and a Swiss quartz chronograph movement.",
                    price = 2400.00,
                    originalPrice = 2800.00,
                    category = "Accessories",
                    imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&q=80&w=600",
                    sizes = "OneSize",
                    colors = "Champagne Gold,Platinum Silver",
                    rating = 4.9,
                    reviewsCount = 112,
                    isFeatured = true,
                    isRecommended = true,
                    isReel = true,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-close-up-of-a-luxury-chronograph-gold-watch-39912-large.mp4"
                ),
                Product(
                    name = "Oversized Acetate Gold Sunglasses",
                    brand = "MJ REVEL",
                    description = "Striking thick hand-beveled Italian acetate frames. Fitted with specialized impact-resistant gold gradient polarized lenses offering 100% UV400 shield block. Inscribed with signature laser-engraved gold branding.",
                    price = 320.00,
                    originalPrice = 320.00,
                    category = "Accessories",
                    imageUrl = "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&q=80&w=600",
                    sizes = "OneSize",
                    colors = "Piano Black / Gold,Amber Tortoise",
                    rating = 4.8,
                    reviewsCount = 45,
                    isFeatured = false,
                    isRecommended = true
                )
            )
            fashionDao.insertProducts(defaultProducts)
        }
    }

    // --- Product operations ---
    suspend fun insertProduct(product: Product) {
        fashionDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        fashionDao.updateProduct(product)
    }

    suspend fun deleteProduct(productId: Int) {
        fashionDao.deleteProductById(productId)
    }

    // --- Cart operations ---
    suspend fun addToCart(productId: Int, selectedSize: String, selectedColor: String) {
        val cartList = cartItems.first()
        val existingItem = cartList.find { 
            it.productId == productId && it.selectedSize == selectedSize && it.selectedColor == selectedColor 
        }
        if (existingItem != null) {
            fashionDao.updateCartQuantity(existingItem.id, existingItem.quantity + 1)
        } else {
            fashionDao.insertCartItem(
                CartItem(
                    productId = productId,
                    selectedSize = selectedSize,
                    selectedColor = selectedColor,
                    quantity = 1
                )
            )
        }
    }

    suspend fun incrementCart(id: Int, currentQuantity: Int) {
        fashionDao.updateCartQuantity(id, currentQuantity + 1)
    }

    suspend fun decrementCart(id: Int, currentQuantity: Int) {
        if (currentQuantity > 1) {
            fashionDao.updateCartQuantity(id, currentQuantity - 1)
        } else {
            fashionDao.deleteCartItem(id)
        }
    }

    suspend fun removeFromCart(id: Int) {
        fashionDao.deleteCartItem(id)
    }

    suspend fun clearCart() {
        fashionDao.clearCart()
    }

    // --- Wishlist operations ---
    suspend fun toggleWishlist(productId: Int) {
        val wishlist = wishlistItems.first()
        val exists = wishlist.any { it.productId == productId }
        if (exists) {
            fashionDao.deleteWishlistItemByProduct(productId)
        } else {
            fashionDao.insertWishlistItem(WishlistItem(productId = productId))
        }
    }

    fun isProductInWishlist(productId: Int): Flow<Boolean> {
        return fashionDao.isProductInWishlist(productId)
    }

    // --- Order operations ---
    suspend fun placeOrder(customerName: String, address: String, phone: String, paymentMethod: String, totalAmount: Double, summary: String) {
        val order = Order(
            customerName = customerName,
            address = address,
            phone = phone,
            paymentMethod = paymentMethod,
            totalAmount = totalAmount,
            itemsSummary = summary,
            status = "Placed"
        )
        fashionDao.insertOrder(order)
        fashionDao.clearCart()
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        // Query of flow is not needed to direct update, let's find the order and update it
        val orders = allOrders.first()
        val order = orders.find { it.id == orderId }
        if (order != null) {
            val updated = order.copy(status = status)
            fashionDao.updateOrder(updated)
        }
    }

    suspend fun deleteOrder(orderId: Int) {
        fashionDao.deleteOrderById(orderId)
    }
}
