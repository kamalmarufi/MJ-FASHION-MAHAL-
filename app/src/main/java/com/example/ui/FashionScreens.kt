package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.GeminiClient
import com.example.data.Order
import com.example.data.Product
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// Formatter for luxury prices
private val currencyFormatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale.US).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}

fun Double.toLuxuryPrice(): String = currencyFormatter.format(this)

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreen(navController: NavController, viewModel: FashionViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var appTitleAlpha by remember { mutableStateOf(0f) }
    var subtitleAlpha by remember { mutableStateOf(0f) }
    var logoScale by remember { mutableStateOf(0.4f) }

    val logoAnimatedScale by animateFloatAsState(
        targetValue = logoScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logo_scale"
    )

    val logoGradient = Brush.linearGradient(
        colors = listOf(RoyalGold, LightSand, SoftBronze)
    )

    LaunchedEffect(Unit) {
        logoScale = 1.0f
        delay(400)
        appTitleAlpha = 1f
        delay(600)
        subtitleAlpha = 1f
        delay(1200)
        navController.navigate("welcome") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack),
        contentAlignment = Alignment.Center
    ) {
        // Aesthetic premium faint circular grids in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = RoyalGold.copy(alpha = 0.04f),
                radius = size.width * 0.7f,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = RoyalGold.copy(alpha = 0.08f),
                radius = size.width * 0.4f,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Monogram Badge
            Box(
                modifier = Modifier
                    .size(105.dp * logoAnimatedScale)
                    .border(width = 1.5.dp, brush = logoGradient, shape = CircleShape)
                    .background(Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MJ",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Light,
                        color = RoyalGold,
                        fontSize = 44.sp,
                        letterSpacing = (-2).sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Brand Title with letter spacing
            AnimatedVisibility(
                visible = appTitleAlpha > 0f,
                enter = fadeIn(animationSpec = tween(1000)) + expandVertically()
            ) {
                Text(
                    text = "MJ FASHION MAHAL",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        letterSpacing = 6.sp,
                        fontSize = 25.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle
            AnimatedVisibility(
                visible = subtitleAlpha > 0f,
                enter = fadeIn(animationSpec = tween(800))
            ) {
                Text(
                    text = "L'ATELIER HAUTE COUTURE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        color = RoyalGold,
                        letterSpacing = 4.sp,
                        fontSize = 11.sp
                    )
                )
            }
        }

        // Royal Crest Footer Info
        Text(
            text = "EST. 2026 • MILAN - DEHLI - NEW YORK",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Thin,
                color = SilverGray,
                letterSpacing = 3.sp,
                fontSize = 9.sp
            )
        )
    }
}


// ==========================================
// 2. WELCOME SCREEN
// ==========================================
@Composable
fun WelcomeScreen(navController: NavController, viewModel: FashionViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
    ) {
        // High luxury fashion model styling banner (Editorial backdrop)
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&q=80&w=800")
                .crossfade(true)
                .build(),
            contentDescription = "Luxury editorial luxury fashion banner",
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
            contentScale = ContentScale.Crop,
            alpha = 0.55f
        )

        // Subtle gold-sand and black ambient gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            PitchBlack.copy(alpha = 0.4f),
                            PitchBlack.copy(alpha = 1.0f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DISCOVER THE ART\nOF FINE APPAREL",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = PlatinumWhite,
                    letterSpacing = 2.sp,
                    lineHeight = 44.sp,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Unveiling bespoke season collections designed exclusively for sophisticated lifestyles. White-glove concierge and absolute craftsmanship.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    color = SilverGray,
                    lineHeight = 22.sp,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Pure Luxury Shop Now button
            Button(
                onClick = { navController.navigate("home") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("shop_now_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalGold,
                    contentColor = PitchBlack
                ),
                shape = RoundedCornerShape(0.dp) // Premium sharp editorial angles
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "EXPLORE THE SEASONS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.5.sp,
                            color = PitchBlack
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Forward to catalog",
                        tint = PitchBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}


// ==========================================
// 3. HOME SCREEN
// ==========================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: FashionViewModel) {
    val products by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProductList by viewModel.allProducts.collectAsStateWithLifecycle()
    val itemsInCart by viewModel.cartItems.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var activeCouponIndex by remember { mutableIntStateOf(0) }
    val carouselPromos = listOf(
        PromoBanner("THE SOVEREIGN MONARCH", "30% OFF PREMIUM TUXEDOS", "https://images.unsplash.com/photo-1621184455862-c163dfb30e0f?auto=format&fit=crop&q=80&w=800"),
        PromoBanner("HAUTE COUTURE EMERALD", "EXQUISITE RESORTWEAR GOWNS", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&q=80&w=800"),
        PromoBanner("ROYAL ACCESSORIES", "HANDFINISHED 18K CHRONOGRAPHS", "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&q=80&w=800")
    )

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .background(CaviarBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Top row brand and utilities
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.navigate("admin_dashboard") },
                        modifier = Modifier
                            .size(42.dp)
                            .background(CharcoalDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Area",
                            tint = RoyalGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "MJ FASHION MAHAL",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            color = PlatinumWhite,
                            letterSpacing = 4.sp,
                            fontSize = 19.sp
                        )
                    )

                    // Cart Icon with elegant Badge
                    Box {
                        IconButton(
                            onClick = { navController.navigate("cart") },
                            modifier = Modifier
                                .size(42.dp)
                                .background(CharcoalDark, CircleShape)
                                .testTag("cart_navigation_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = "Active Shopping Cart",
                                tint = PlatinumWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (itemsInCart.isNotEmpty()) {
                            val cartItemCount = itemsInCart.sumOf { it.quantity }
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopEnd)
                                    .background(RoyalGold, CircleShape)
                                    .border(width = 1.dp, color = PitchBlack, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cartItemCount.toString(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = PitchBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Premium Search bar input with custom style
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = {
                        Text(
                            "Search silk, emerald, bespoke watches...",
                            color = SilverGray,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Light)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = RoyalGold
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("catalog_search_bar"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PlatinumWhite,
                        unfocusedTextColor = PlatinumWhite,
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = SoftCharcoal,
                        cursorColor = RoyalGold,
                        focusedContainerColor = CharcoalDark,
                        unfocusedContainerColor = CharcoalDark
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(0.dp) // Sharp editorial borders
                )
            }
        },
        bottomBar = {
            HomeScreenBottomBar(navController, "home")
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
        ) {
            // Horizontal Categories Pills
            item {
                val categoryOptions = listOf("All", "Men", "Women", "Kids", "Shoes", "Accessories")
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categoryOptions) { cat ->
                        val isSelected = cat.equals(selectedCategory, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clickable { viewModel.selectCategory(cat) }
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) RoyalGold else SoftCharcoal,
                                    shape = RoundedCornerShape(0.dp)
                                )
                                .background(if (isSelected) RoyalGold else Color.Transparent)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = cat.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) PitchBlack else PlatinumWhite,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Light,
                                    letterSpacing = 1.5.sp
                                )
                            )
                        }
                    }
                }
            }

            // Promotional Slider (Carousel)
            item {
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(4000)
                        activeCouponIndex = (activeCouponIndex + 1) % carouselPromos.size
                    }
                }

                val promo = carouselPromos[activeCouponIndex]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(0.dp))
                ) {
                    // Slide background image
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(promo.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = promo.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.65f
                    )

                    // Velvet visual overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, PitchBlack.copy(alpha = 0.85f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "TRENDING NOW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = promo.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = PlatinumWhite,
                                fontSize = 21.sp,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = promo.subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Light,
                                color = SilverGray,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    // Bullet Indicators
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        carouselPromos.forEachIndexed { i, _ ->
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        if (activeCouponIndex == i) RoyalGold else MutedSlate,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            // Flash Sale Section
            item {
                FlashSaleSection(viewModel, navController)
            }

            // Category Title - Catalogue
            item {
                Text(
                    text = "${selectedCategory.uppercase()} SELECTION",
                    modifier = Modifier.padding(start = 16.dp, top = 22.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        letterSpacing = 2.5.sp,
                        fontSize = 14.sp
                    )
                )
            }

            // Catalogue Grid List inside LazyColumn (Nested scrolling avoidance bypass)
            if (products.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "Empty Catalog",
                            modifier = Modifier.size(54.dp),
                            tint = SoftCharcoal
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Luxury Garments Available",
                            color = PlatinumWhite,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Try refining your search text or add products in admin.",
                            color = SilverGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                // Chunk products list into pairs for direct composable columns inside our single LazyColumn container.
                // This preserves vertical layout scrolling performance and eliminates nested scrolling viewport issues!
                val chunks = products.chunked(2)
                items(chunks) { rowPair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (product in rowPair) {
                            Box(modifier = Modifier.weight(1f)) {
                                ProductGridCard(
                                    product = product,
                                    viewModel = viewModel,
                                    onClick = {
                                        viewModel.selectProduct(product)
                                        navController.navigate("product_details")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (rowPair.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Editorial Reels Section (Interactive Fashion Reels list)
            item {
                LuxuryFashionReelsSection(viewModel, navController)
            }

            item {
                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

data class PromoBanner(
    val title: String,
    val subtitle: String,
    val imageUrl: String
)

@Composable
fun ProductGridCard(
    product: Product,
    viewModel: FashionViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isWishlisted by viewModel.isWishlisted(product.id).collectAsStateWithLifecycle(initialValue = false)
    val discountPercent = (((product.originalPrice - product.price) / product.originalPrice) * 100).toInt()

    Card(
        modifier = modifier
            .border(width = 0.5.dp, color = CharcoalDark, shape = RoundedCornerShape(0.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CaviarBlack),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                // Image
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Velvet Top shading gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(PitchBlack.copy(alpha = 0.35f), Color.Transparent, PitchBlack.copy(alpha = 0.15f))
                            )
                        )
                )

                // Discount Badge tags
                if (discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(CrimsonGold)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "-$discountPercent%",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = PlatinumWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }

                // Wishlist Toggle Circle Action Button
                IconButton(
                    onClick = { viewModel.toggleProductWishlist(product) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .background(PitchBlack.copy(alpha = 0.6f), CircleShape)
                        .testTag("wishlist_toggle_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Add to Wishlist",
                        tint = if (isWishlisted) RoyalGold else PlatinumWhite,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Brand Sub-shingle at the very bottom of the card block
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .background(PitchBlack.copy(alpha = 0.65f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = product.brand,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = RoyalGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.5.sp
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Serif,
                        color = PlatinumWhite,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = product.price.toLuxuryPrice(),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = RoyalGold,
                            fontSize = 15.sp
                        )
                    )

                    if (discountPercent > 0) {
                        Text(
                            text = product.originalPrice.toLuxuryPrice(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SilverGray,
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Rating stars
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = RoyalGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PlatinumWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "(${product.reviewsCount})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SilverGray,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}


// ==========================================
// 4. PRODUCT DETAILS SCREEN
// ==========================================
@Composable
fun ProductDetailsScreen(navController: NavController, viewModel: FashionViewModel) {
    val product by viewModel.selectedProduct.collectAsStateWithLifecycle()
    val isWishlisted = product?.let {
        viewModel.isWishlisted(it.id).collectAsStateWithLifecycle(initialValue = false)
    }

    if (product == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("Select a garment from the curated catalog.", color = PlatinumWhite)
        }
        return
    }

    val currentProduct = product!!
    val discountPercent = (((currentProduct.originalPrice - currentProduct.price) / currentProduct.originalPrice) * 100).toInt()

    // Configuration selections state
    val sizes = currentProduct.sizes.split(",")
    var selectedSize by remember { mutableStateOf(sizes.firstOrNull() ?: "M") }

    val colors = currentProduct.colors.split(",")
    var selectedColor by remember { mutableStateOf(colors.firstOrNull() ?: "Pure Black") }

    // AI Outfit Advisor State
    var showAiStylist by remember { mutableStateOf(false) }
    var stylistPromptText by remember { mutableStateOf("") }
    val aiResponse by viewModel.aiRecommendationResult.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiRecommendationLoading.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CaviarBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to list",
                        tint = PlatinumWhite
                    )
                }

                Text(
                    text = currentProduct.brand,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = RoyalGold,
                        letterSpacing = 3.sp
                    )
                )

                IconButton(
                    onClick = { viewModel.toggleProductWishlist(currentProduct) }
                ) {
                    Icon(
                        imageVector = if (isWishlisted?.value == true) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Toggle wishlist item",
                        tint = if (isWishlisted?.value == true) RoyalGold else PlatinumWhite
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
                .verticalScroll(rememberScrollState())
        ) {
            // Elegant Single Image Display Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(390.dp)
                    .background(CaviarBlack)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(currentProduct.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = currentProduct.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Bottom shade overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, PitchBlack.copy(alpha = 0.8f))
                            )
                        )
                )

                // Discount Badge overlay
                if (discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .background(CrimsonGold)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$discountPercent% EXCLUSIVE REDUCTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PlatinumWhite,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
            }

            // Description details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = currentProduct.name,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        fontSize = 25.sp,
                        letterSpacing = 0.5.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Price display row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = currentProduct.price.toLuxuryPrice(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    )

                    if (discountPercent > 0) {
                        Text(
                            text = currentProduct.originalPrice.toLuxuryPrice(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = SilverGray,
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 16.sp
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .border(width = 0.5.dp, color = RoyalGold)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "WHITE GLOVE DELIVERY",
                            color = RoyalGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Product Rating Star and reviews summary Count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Review Star",
                                tint = if (index < currentProduct.rating.toInt()) RoyalGold else SoftCharcoal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = "${currentProduct.rating} Stars",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PlatinumWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Text(
                        text = "(${currentProduct.reviewsCount} Luxury Testimonials)",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverGray)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Structured Description
                Text(
                    text = currentProduct.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        color = SilverGray,
                        lineHeight = 22.sp,
                        fontSize = 14.sp
                    )
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Size selection
                Text(
                    text = "SELECT CURATED FIT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PlatinumWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Fit pill row selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sizes.forEach { size ->
                        val isSelected = size == selectedSize
                        Box(
                            modifier = Modifier
                                .clickable { selectedSize = size }
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) RoyalGold else SoftCharcoal,
                                    shape = RoundedCornerShape(0.dp)
                                )
                                .background(if (isSelected) RoyalGold.copy(alpha = 0.15f) else Color.Transparent)
                                .size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = size.trim().uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) RoyalGold else PlatinumWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Color choices selection
                Text(
                    text = "CURATED HUE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PlatinumWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    colors.forEach { colName ->
                        val isSelected = colName == selectedColor
                        Box(
                            modifier = Modifier
                                .clickable { selectedColor = colName }
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) RoyalGold else SoftCharcoal,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .background(CharcoalDark, shape = RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Little colored circle
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            when {
                                                colName.contains("Black", true) -> Color.Black
                                                colName.contains("Gold", true) -> RoyalGold
                                                colName.contains("White", true) -> PlatinumWhite
                                                colName.contains("Cream", true) -> SoftBronze
                                                colName.contains("Emerald", true) -> Color(0xFF0F5257)
                                                colName.contains("Crimson", true) -> CrimsonGold
                                                colName.contains("Navy", true) -> Color(0xFF0F2C59)
                                                else -> RoyalGold
                                            },
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = colName.trim(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isSelected) RoyalGold else PlatinumWhite,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // AI Outfitter Collapsible Stylist Dashboard
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(width = 0.5.dp, color = RoyalGold)
                        .background(CaviarBlack)
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAiStylist = !showAiStylist },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Stylist logo",
                                    tint = RoyalGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "MJ PERSONAL AI STYLIST",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        color = PlatinumWhite,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                            Icon(
                                imageVector = if (showAiStylist) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle style adviser drawer",
                                tint = RoyalGold
                            )
                        }

                        if (showAiStylist) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Ask how to style and coordinate this '${currentProduct.name}'. Our premium AI counsel will generate an exquisite tailored recommendation lookbook.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SilverGray,
                                    lineHeight = 16.sp,
                                    fontSize = 11.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons ready for suggestions
                            val suggestions = listOf(
                                "Style this item for a summer wedding",
                                "Provide details of materials and fit",
                                "What accessories pair with this classic?"
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(suggestions) { keyword ->
                                    Box(
                                        modifier = Modifier
                                            .clickable {
                                                stylistPromptText = keyword
                                                viewModel.getAIOutfitSuggestion("Style advice for ${currentProduct.brand} ${currentProduct.name} ($selectedColor, Size $selectedSize): $keyword")
                                            }
                                            .border(width = 0.5.dp, color = RoyalGold.copy(0.4f))
                                            .background(CharcoalDark)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(keyword, color = RoyalGold, fontSize = 10.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = stylistPromptText,
                                    onValueChange = { stylistPromptText = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_stylist_query_input"),
                                    placeholder = { Text("Ask your advisor...", color = MutedSlate, fontSize = 12.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = PlatinumWhite,
                                        unfocusedTextColor = PlatinumWhite,
                                        focusedBorderColor = RoyalGold,
                                        unfocusedBorderColor = SoftCharcoal
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (stylistPromptText.isNotBlank()) {
                                            viewModel.getAIOutfitSuggestion("Style advice for ${currentProduct.brand} ${currentProduct.name} (Color: $selectedColor, Size: $selectedSize): $stylistPromptText")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                    shape = RoundedCornerShape(0.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Send, contentDescription = "Submit query to AI model", tint = PitchBlack, modifier = Modifier.size(16.dp))
                                }
                            }

                            if (aiLoading) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = RoyalGold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Drafting exclusive style board...", color = SilverGray, fontSize = 11.sp, fontStyle = FontStyle.Italic)
                                }
                            }

                            if (aiResponse.isNotBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text("STYLING RECORD:", color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                SelectionContainer {
                                    Text(
                                        text = aiResponse,
                                        color = PlatinumWhite,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CharcoalDark)
                                            .padding(12.dp)
                                            .testTag("ai_response_text")
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Shopping triggers Add to Cart & Buy Now buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.addProductToCart(currentProduct, selectedSize, selectedColor)
                            Toast.makeText(context, "${currentProduct.name} added with White-Glove checkout.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("add_to_cart_button"),
                        border = BorderStroke(1.dp, PlatinumWhite),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text(
                            text = "ADD TO CART",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = PlatinumWhite,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 1.5.sp
                            )
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.addProductToCart(currentProduct, selectedSize, selectedColor)
                            navController.navigate("cart")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("buy_now_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text(
                            text = "BUY NOW",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = PitchBlack,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Editorial Customer Testimonials
                Text(
                    text = "VIP REVIEWS & TESTIMONIALS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PlatinumWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                val mockReviews = listOf(
                    MockReview("Duchess of Westminster", 5, "An absolute triumph. The fit matches bespoke sizing perfectly, the stitching exhibits supreme craftsmanship."),
                    MockReview("Sir Julian Fletcher", 4, "Truly sublime drape on the silk blend material, arrived in immaculate white premium hatboxes.")
                )

                mockReviews.forEach { review ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(review.name, color = RoyalGold, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                            Row {
                                repeat(review.stars) {
                                    Icon(Icons.Default.Star, null, tint = RoyalGold, modifier = Modifier.size(11.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${review.comment}\"",
                            color = SilverGray,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontStyle = FontStyle.Italic
                        )
                        Divider(color = CharcoalDark, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

data class MockReview(val name: String, val stars: Int, val comment: String)


// ==========================================
// 5. CART SCREEN
// ==========================================
@Composable
fun CartScreen(navController: NavController, viewModel: FashionViewModel) {
    val cartProducts by viewModel.cartProducts.collectAsStateWithLifecycle()
    val subtotal by viewModel.cartSubtotal.collectAsStateWithLifecycle()
    val tax by viewModel.cartTax.collectAsStateWithLifecycle()
    val totalAmount by viewModel.cartTotal.collectAsStateWithLifecycle()

    var couponInput by remember { mutableStateOf("") }
    var couponApplied by remember { mutableStateOf(false) }
    var couponError by remember { mutableStateOf(false) }

    val discountMultiplier = if (couponApplied) 0.50 else 1.0
    val finalSubtotal = subtotal * discountMultiplier
    val finalTax = finalSubtotal * 0.05
    val finalTotal = if (subtotal > 0) finalSubtotal + finalTax + 25.0 else 0.0

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CaviarBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
                }
                Text(
                    text = "CART ATELIER",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        letterSpacing = 2.5.sp,
                    ),
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        },
        bottomBar = {
            HomeScreenBottomBar(navController, "cart")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
        ) {
            if (cartProducts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = "Empty luggage cart bag",
                        tint = SoftCharcoal,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "YOUR BAG IS EMPTY",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            color = PlatinumWhite,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Curate magnificent styling selections from our active catalog.",
                        color = SilverGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { navController.navigate("home") },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text("SHOP THE LOOKS", color = PitchBlack, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    items(cartProducts) { item ->
                        CartItemRow(item, viewModel)
                    }

                    // Luxury coupon application block
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.5.dp, color = CharcoalDark)
                                .background(CaviarBlack)
                                .padding(16.dp)
                        ) {
                            Text(
                                "PROMOTIONAL VOUCHER CODE",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = RoyalGold,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = {
                                        couponInput = it
                                        couponError = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("coupon_input_field"),
                                    placeholder = { Text("Enter MJLUXE50 (50% Off)", color = MutedSlate, fontSize = 12.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = PlatinumWhite,
                                        unfocusedTextColor = PlatinumWhite,
                                        focusedBorderColor = RoyalGold,
                                        unfocusedBorderColor = SoftCharcoal
                                    ),
                                    shape = RoundedCornerShape(0.dp)
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Button(
                                    onClick = {
                                        if (couponInput.trim().equals("MJLUXE50", ignoreCase = true)) {
                                            couponApplied = true
                                            couponError = false
                                        } else {
                                            couponApplied = false
                                            couponError = true
                                        }
                                    },
                                    modifier = Modifier.height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                    shape = RoundedCornerShape(0.dp)
                                ) {
                                    Text(if (couponApplied) "APPLIED" else "REDEEM", color = PitchBlack, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (couponApplied) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Active discount success badge", tint = RoyalGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("50% Luxury VIP reduction activated successfully.", color = RoyalGold, fontSize = 11.sp)
                                }
                            }

                            if (couponError) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Invalid luxury concierge code. Try MJLUXE50", color = CrimsonGold, fontSize = 11.sp)
                            }
                        }
                    }

                    // Calculation breakdown card
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.5.dp, color = CharcoalDark)
                                .background(CaviarBlack)
                                .padding(18.dp)
                        ) {
                            Text(
                                "ESTIMATED SUMMARY",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FontFamily.Serif,
                                    color = PlatinumWhite,
                                    letterSpacing = 1.5.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            SummaryRow("Bespoke Atelier Subtotal", subtotal.toLuxuryPrice())

                            if (couponApplied) {
                                SummaryRow("Voucher Discount (50% Off)", "- ${(subtotal * 0.5).toLuxuryPrice()}", RoyalGold)
                            }

                            // Luxury tax
                            SummaryRow("Value-Added Luxury Tax (5%)", finalTax.toLuxuryPrice())

                            // White glove courier description
                            SummaryRow("White-Glove Insured Shipping", "$25.00")

                            Divider(color = SoftCharcoal, modifier = Modifier.padding(vertical = 12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ROYAL TOTAL", color = PlatinumWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(finalTotal.toLuxuryPrice(), color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Proceed checkout button
                Button(
                    onClick = { navController.navigate("checkout") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp)
                        .testTag("checkout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(
                        "PROCEED TO WHITE-GLOVE CHECKOUT",
                        color = PitchBlack,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryRow(title: String, amount: String, valueColor: Color = PlatinumWhite) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = SilverGray, fontSize = 13.sp)
        Text(amount, color = valueColor, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

@Composable
fun CartItemRow(item: CartProduct, viewModel: FashionViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = CharcoalDark)
            .background(CaviarBlack)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(item.product.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = item.product.name,
            modifier = Modifier
                .size(75.dp)
                .clip(RoundedCornerShape(0.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Product Details Column
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.product.brand,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = RoyalGold,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.5.sp
                )
            )

            Text(
                text = item.product.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Serif,
                    color = PlatinumWhite,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Selection labels (size, color)
            Text(
                text = "Size: ${item.cartItem.selectedSize}  |  Hue: ${item.cartItem.selectedColor}",
                color = SilverGray,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = (item.product.price * item.cartItem.quantity).toLuxuryPrice(),
                color = RoyalGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Quantity controls
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = { viewModel.removeFromCart(item.cartItem.id) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete item", tint = CrimsonGold, modifier = Modifier.size(18.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { viewModel.decrementCartItem(item.cartItem.id, item.cartItem.quantity) },
                    modifier = Modifier
                        .size(26.dp)
                        .background(CharcoalDark)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus", tint = PlatinumWhite, modifier = Modifier.size(12.dp))
                }

                Text(
                    text = item.cartItem.quantity.toString(),
                    color = PlatinumWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                IconButton(
                    onClick = { viewModel.incrementCartItem(item.cartItem.id, item.cartItem.quantity) },
                    modifier = Modifier
                        .size(26.dp)
                        .background(CharcoalDark)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = PlatinumWhite, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}


// ==========================================
// 6. CHECKOUT SCREEN
// ==========================================
@Composable
fun CheckoutScreen(navController: NavController, viewModel: FashionViewModel) {
    val cartProducts by viewModel.cartProducts.collectAsStateWithLifecycle()
    val totalAmount by viewModel.cartTotal.collectAsStateWithLifecycle()

    val profileAddress by viewModel.customerAddress.collectAsStateWithLifecycle()
    val profilePhone by viewModel.customerPhone.collectAsStateWithLifecycle()
    val profileName by viewModel.customerName.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var addressInput by remember { mutableStateOf(profileAddress) }
    var phoneInput by remember { mutableStateOf(profilePhone) }
    var selectedPaymentMethod by remember { mutableStateOf("UPI Tiered Payment") }

    val coroutineScope = rememberCoroutineScope()
    var orderSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CaviarBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
                }
                Text(
                    text = "SECURE PORTAL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        letterSpacing = 2.5.sp,
                    ),
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "RECEIVING ARISTOCRAT DETAILS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Predecorated inputs
                Text("Noble Name", color = SilverGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                OutlinedTextField(
                    value = profileName,
                    onValueChange = {},
                    enabled = false, // profile name must be matched
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = PlatinumWhite,
                        disabledBorderColor = CharcoalDark,
                        disabledContainerColor = CaviarBlack
                    ),
                    shape = RoundedCornerShape(0.dp)
                )

                Text("Delivery Address (Insured Courier)", color = SilverGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("checkout_address_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PlatinumWhite,
                        unfocusedTextColor = PlatinumWhite,
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = CharcoalDark,
                        focusedContainerColor = CaviarBlack,
                        unfocusedContainerColor = CaviarBlack
                    ),
                    shape = RoundedCornerShape(0.dp)
                )

                Text("Priority Mobile Contact", color = SilverGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .testTag("checkout_phone_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PlatinumWhite,
                        unfocusedTextColor = PlatinumWhite,
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = CharcoalDark,
                        focusedContainerColor = CaviarBlack,
                        unfocusedContainerColor = CaviarBlack
                    ),
                    shape = RoundedCornerShape(0.dp)
                )

                Text(
                    text = "CONCIERGE PAYMENT METRIC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // Selectable VIP options
                val paymentGateways = listOf(
                    "UPI Tiered Payment (Gpay / Paytm)",
                    "Elite Card (Visa Platinum / Amex)",
                    "White-Glove COD (Cash On Delivery)"
                )

                paymentGateways.forEach { gateway ->
                    val isSelected = gateway == selectedPaymentMethod
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .border(width = 1.dp, color = if (isSelected) RoyalGold else CharcoalDark)
                            .background(CaviarBlack)
                            .clickable { selectedPaymentMethod = gateway }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPaymentMethod = gateway },
                            colors = RadioButtonDefaults.colors(selectedColor = RoyalGold, unselectedColor = MutedSlate)
                        )
                        Text(gateway, color = PlatinumWhite, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Light)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Summary inside box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(width = 0.5.dp, color = CharcoalDark)
                        .background(CaviarBlack)
                        .padding(16.dp)
                ) {
                    Text("GOLD-TIER TRANSACTION CERTIFICATE", color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    cartProducts.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.product.name, color = PlatinumWhite, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("x${item.cartItem.quantity}", color = SilverGray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
                            Text((item.product.price * item.cartItem.quantity).toLuxuryPrice(), color = RoyalGold, fontSize = 12.sp)
                        }
                    }
                    Divider(color = CharcoalDark, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GRAND TOTAL OUTLAY", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(totalAmount.toLuxuryPrice(), color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Place Order Button
                Button(
                    onClick = {
                        if (addressInput.isBlank() || phoneInput.isBlank()) {
                            Toast.makeText(context, "Please fulfill all receiving metrics.", Toast.LENGTH_SHORT).show()
                        } else {
                            // Place real order in ViewModel!
                            viewModel.placeOrder(addressInput, phoneInput, selectedPaymentMethod)
                            orderSuccessDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("place_order_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(
                        "AUTHORIZE & PLACE ORDER",
                        color = PitchBlack,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            }

            // Beautiful Order success Overlay
            if (orderSuccessDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PitchBlack.copy(alpha = 0.95f))
                        .clickable { /* Block clicks */ },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .border(width = 1.dp, color = RoyalGold)
                            .background(CaviarBlack)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Monogram Logo animation
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(RoyalGold.copy(0.12f), CircleShape)
                                .border(width = 1.5.dp, color = RoyalGold, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Order checked success badge icon",
                                tint = RoyalGold,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "ORDER CERTIFIED",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = RoyalGold,
                                letterSpacing = 3.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Your request has been placed in our elite queue. Standard white-glove couriers will prepare transit. Tracking available.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = PlatinumWhite,
                                fontWeight = FontWeight.Light,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = {
                                orderSuccessDialog = false
                                navController.navigate("profile") {
                                    popUpTo("home")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("TRACK SHIPMENT", color = PitchBlack, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 7. PROFILE SCREEN
// ==========================================
@Composable
fun ProfileScreen(navController: NavController, viewModel: FashionViewModel) {
    val name by viewModel.customerName.collectAsStateWithLifecycle()
    val email by viewModel.customerEmail.collectAsStateWithLifecycle()
    val phone by viewModel.customerPhone.collectAsStateWithLifecycle()
    val address by viewModel.customerAddress.collectAsStateWithLifecycle()
    val pushNotifications by viewModel.pushNotificationsEnabled.collectAsStateWithLifecycle()

    val orders by viewModel.allOrders.collectAsStateWithLifecycle()
    val wishlistDetails by viewModel.wishlistDetails.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("HISTORY") } // HISTORY, WISHLIST, SETTINGS
    val context = LocalContext.current

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .background(CaviarBlack)
                    .statusBarsPadding()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "VIP PORTFOLIO",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = PlatinumWhite,
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center
                    )
                )

                // Simple Profile Identity Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(CharcoalDark, CircleShape)
                            .border(width = 1.dp, color = RoyalGold, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.split(" ").lastOrNull()?.take(2)?.uppercase() ?: "VIP",
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column {
                        Text(name, color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp, fontFamily = FontFamily.Serif)
                        Text("MEMBERSHIP: MJ GOLD ELITE", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(email, color = SilverGray, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Selector Tabs TabRow
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("HISTORY", "WISHLIST", "PREFERENCES").forEach { tab ->
                        val isSelected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = tab }
                                .drawBehind {
                                    if (isSelected) {
                                        drawLine(
                                            color = RoyalGold,
                                            start = androidx.compose.ui.geometry.Offset(0f, size.height),
                                            end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                                            strokeWidth = 3.dp.toPx()
                                        )
                                    }
                                }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) RoyalGold else SilverGray,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Light,
                                    letterSpacing = 1.5.sp
                                )
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            HomeScreenBottomBar(navController, "profile")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
        ) {
            when (activeTab) {
                "HISTORY" -> {
                    if (orders.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Default.History, contentDescription = "Order empty log", tint = SoftCharcoal, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("NO TRANSACTIONS RECORDED", color = PlatinumWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("When you acquire luxury items, certificates will populate here.", color = SilverGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(orders) { order ->
                                OrderRecordCard(order, viewModel)
                            }
                        }
                    }
                }

                "WISHLIST" -> {
                    if (wishlistDetails.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Outlined.Favorite, contentDescription = "Empty heart", tint = SoftCharcoal, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("WISHLIST IS COLD", color = PlatinumWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("Heart beautiful collections on catalog grids to access later.", color = SilverGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(wishlistDetails) { product ->
                                ProductGridCard(
                                    product = product,
                                    viewModel = viewModel,
                                    onClick = {
                                        viewModel.selectProduct(product)
                                        navController.navigate("product_details")
                                    }
                                )
                            }
                        }
                    }
                }

                "PREFERENCES" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text("SECURE INTEGRATION", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

                        // WhatsApp Integration element
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse("https://wa.me/919876543210?text=Hello%20MJ%20Fashion%20Mahal%20Atelier,%20I%20would%20like%20to%20request%20concierge%20assistance.")
                                    }
                                    context.startActivity(intent)
                                }
                                .border(width = 0.5.dp, color = Color(0xFF25D366))
                                .background(CaviarBlack)
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = "Support logo agent", tint = Color(0xFF25D366))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("INSTANT WHATSAPP SUPPORT", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Converse directly with a personal concierge manager.", color = Color(0xFF25D366), fontSize = 11.sp)
                                    }
                                }
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Arrow right helper", tint = Color(0xFF25D366))
                            }
                        }

                        // Profile editing fields inline
                        Text("VIP CLIENT DETAILS CODES", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleNotifications() }
                                .border(width = 0.5.dp, color = CharcoalDark)
                                .background(CaviarBlack)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("CONCIERGE NOTIFICATIONS", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Push alerts for flash sales and order tracking updates.", color = SilverGray, fontSize = 11.sp)
                            }
                            Switch(
                                checked = pushNotifications,
                                onCheckedChange = { viewModel.toggleNotifications() },
                                colors = SwitchDefaults.colors(checkedThumbColor = RoyalGold, checkedTrackColor = CharcoalDark)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.5.dp, color = CharcoalDark)
                                .background(CaviarBlack)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("EST. CREDENTIALS MATRIX", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Divider(color = CharcoalDark)
                            SettingPairLabel("White Glove Address", address)
                            SettingPairLabel("Encrypted Phone", phone)
                            SettingPairLabel("VIP Tier Status", "Gold Crest Royal Membership")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingPairLabel(title: String, value: String) {
    Column {
        Text(title, color = SilverGray, fontSize = 10.sp)
        Text(value, color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun OrderRecordCard(order: Order, viewModel: FashionViewModel) {
    val dateString = remember(order.timestamp) {
        val formatter = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        formatter.format(Date(order.timestamp))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = CharcoalDark)
            .background(CaviarBlack)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CERTIFICATE NO: #920-00${order.id}", color = SilverGray, fontSize = 10.sp)
                    Text(dateString, color = PlatinumWhite, fontSize = 11.sp, fontWeight = FontWeight.Light)
                }

                Box(
                    modifier = Modifier
                        .background(
                            when (order.status) {
                                "Placed" -> RoyalGold.copy(0.12f)
                                "Processing" -> Color.Blue.copy(0.12f)
                                "Delivered" -> Color.Green.copy(0.12f)
                                else -> RoyalGold.copy(0.12f)
                            }
                        )
                        .border(
                            width = 0.5.dp,
                            color = when (order.status) {
                                "Placed" -> RoyalGold
                                "Processing" -> Color.Cyan
                                "Delivered" -> Color.Green
                                else -> RoyalGold
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(order.status.uppercase(), color = RoyalGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            Divider(color = CharcoalDark, modifier = Modifier.padding(vertical = 12.dp))

            Text("ACQUIRED COLLECTIONS:", color = SilverGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(order.itemsSummary, color = PlatinumWhite, fontSize = 12.sp, fontWeight = FontWeight.Light, modifier = Modifier.padding(top = 4.dp))

            Divider(color = CharcoalDark, modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("FUNDS DETAILED", color = SilverGray, fontSize = 9.sp)
                    Text(order.totalAmount.toLuxuryPrice(), color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                if (order.status == "Placed") {
                    OutlinedButton(
                        onClick = { viewModel.cancelOrder(order.id) },
                        border = BorderStroke(0.5.dp, CrimsonGold),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("CANCEL REQUEST", color = CrimsonGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ==========================================
// 8. ADMIN DASHBOARD SCREEN
// ==========================================
@Composable
fun AdminDashboardScreen(navController: NavController, viewModel: FashionViewModel) {
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val orders by viewModel.allOrders.collectAsStateWithLifecycle()

    var activeAdminTab by remember { mutableStateOf("METRICS") } // METRICS, UPLOAD, ORDERS, CLIENTS

    // Form inputs for new products
    var pName by remember { mutableStateOf("") }
    var pBrand by remember { mutableStateOf("MJ HAUTE COUTURE") }
    var pDesc by remember { mutableStateOf("") }
    var pPrice by remember { mutableStateOf("") }
    var pOrigPrice by remember { mutableStateOf("") }
    var pCategory by remember { mutableStateOf("Women") }
    var pSizes by remember { mutableStateOf("S,M,L,XL") }
    var pColors by remember { mutableStateOf("Pure Black,Royal Gold") }
    var pImgUrl by remember { mutableStateOf("") }

    val context = LocalContext.current

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .background(CaviarBlack)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
                    }
                    Text(
                        text = "MJ ADMIN DASHBOARD",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = RoyalGold,
                            letterSpacing = 2.sp,
                        ),
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                // Tab buttons switcher
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("METRICS", "UPLOAD", "ORDERS", "CLIENTS").forEach { tab ->
                        val isSelected = tab == activeAdminTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeAdminTab = tab }
                                .drawBehind {
                                    if (isSelected) {
                                        drawLine(
                                            color = RoyalGold,
                                            start = androidx.compose.ui.geometry.Offset(0f, size.height),
                                            end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                                            strokeWidth = 3.dp.toPx()
                                        )
                                    }
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) RoyalGold else SilverGray,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Light,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PitchBlack)
        ) {
            when (activeAdminTab) {
                "METRICS" -> {
                    val totalTurnover = orders.sumOf { it.totalAmount }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("ATELIER FINANCIAL PERFORMANCE", color = PlatinumWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

                        AdminMetricCard("👑 GROSS REGISTERED FUNDS", totalTurnover.toLuxuryPrice(), "All successful boutique checkouts aggregated.", RoyalGold)
                        AdminMetricCard("📦 DISPATCH ORDER BULK", orders.size.toString(), "Orders requested.", PlatinumWhite)
                        AdminMetricCard("👗 ACTIVE HOUSE MODEL RECORDS", products.size.toString(), "Garments currently live in inventory.", PlatinumWhite)

                        Spacer(modifier = Modifier.height(14.dp))

                        // Curated chart showing category sizes as simple aesthetic bars
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.5.dp, color = CharcoalDark)
                                .background(CaviarBlack)
                                .padding(16.dp)
                        ) {
                            Text("CATEGORY DENSITY FACTOR", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(14.dp))
                            listOf("Men", "Women", "Kids", "Shoes", "Accessories").forEach { cat ->
                                val count = products.count { it.category.equals(cat, true) }
                                val total = products.size.coerceAtLeast(1)
                                val fraction = count.toFloat() / total
                                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(cat, color = SilverGray, fontSize = 12.sp)
                                        Text("$count items", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    // Progress bar representation
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .background(CharcoalDark)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .fillMaxHeight()
                                                .background(RoyalGold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "UPLOAD" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("UPLOAD NEW SEASON SKU", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

                        OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Garment Name", color = SilverGray) }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))
                        OutlinedTextField(value = pBrand, onValueChange = { pBrand = it }, label = { Text("Exclusive Brand", color = SilverGray) }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))
                        OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Long Description", color = SilverGray) }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = pPrice, onValueChange = { pPrice = it }, label = { Text("Sale Price ($)", color = SilverGray) }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))
                            OutlinedTextField(value = pOrigPrice, onValueChange = { pOrigPrice = it }, label = { Text("Original Price ($)", color = SilverGray) }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))
                        }

                        // Category Dropdown options
                        Column {
                            Text("Select Category Option", color = SilverGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Men", "Women", "Kids", "Shoes", "Accessories").forEach { cat ->
                                    val isSelected = cat == pCategory
                                    Box(
                                        modifier = Modifier
                                            .clickable { pCategory = cat }
                                            .border(width = 0.5.dp, color = if (isSelected) RoyalGold else CharcoalDark)
                                            .background(if (isSelected) RoyalGold.copy(0.12f) else CaviarBlack)
                                            .padding(6.dp)
                                    ) {
                                        Text(cat, color = if (isSelected) RoyalGold else PlatinumWhite, fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(value = pSizes, onValueChange = { pSizes = it }, label = { Text("Sizes (comma-separated)", color = SilverGray) }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))
                        OutlinedTextField(value = pColors, onValueChange = { pColors = it }, label = { Text("Colors (comma-separated)", color = SilverGray) }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors(), shape = RoundedCornerShape(0.dp))

                        OutlinedTextField(
                            value = pImgUrl,
                            onValueChange = { pImgUrl = it },
                            label = { Text("Image HTTP URL or blank for auto-model image", color = SilverGray) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = adminFieldColors(),
                            shape = RoundedCornerShape(0.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (pName.isBlank() || pPrice.isBlank()) {
                                    Toast.makeText(context, "Full specifications required.", Toast.LENGTH_SHORT).show()
                                } else {
                                    val priceVal = pPrice.toDoubleOrNull() ?: 100.0
                                    val origPriceVal = pOrigPrice.toDoubleOrNull() ?: priceVal
                                    val finalImg = if (pImgUrl.isNotBlank()) pImgUrl else "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?auto=format&fit=crop&q=80&w=600"

                                    val newProduct = Product(
                                        name = pName,
                                        brand = pBrand,
                                        description = pDesc,
                                        price = priceVal,
                                        originalPrice = origPriceVal,
                                        category = pCategory,
                                        imageUrl = finalImg,
                                        sizes = pSizes,
                                        colors = pColors,
                                        rating = 4.8,
                                        reviewsCount = 1
                                    )

                                    viewModel.uploadProduct(newProduct)
                                    Toast.makeText(context, "Garment loaded onto active storefront", Toast.LENGTH_SHORT).show()

                                    // reset inputs
                                    pName = ""
                                    pDesc = ""
                                    pPrice = ""
                                    pOrigPrice = ""
                                    pImgUrl = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("upload_product_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            shape = RoundedCornerShape(0.dp)
                        ) {
                            Text("LOAD ITEM TO STOREFRONT", color = PitchBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "ORDERS" -> {
                    if (orders.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No boutique orders placed yet.", color = SilverGray)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(orders) { order ->
                                AdminOrderManageCard(order, viewModel)
                            }
                        }
                    }
                }

                "CLIENTS" -> {
                    val vipCustomers = listOf(
                        VipCustomer("Lord Kamal Marofi", "kamalmarofi0786@gmail.com", "Gold Crest Level", "$3,840"),
                        VipCustomer("Lady Caroline Astbury", "caroline.astbury@parisian.edu", "Sapphire Concierge Level", "$1,450"),
                        VipCustomer("His Highness Kabir Khan", "kabir.monaco@royal.sa", "Diamond Patron Level", "$6,800")
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vipCustomers) { customer ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(width = 0.5.dp, color = CharcoalDark)
                                    .background(CaviarBlack)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(customer.name, color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(customer.email, color = SilverGray, fontSize = 11.sp)
                                    Text(customer.level, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("AGGREGATE TRANSFERS", color = SilverGray, fontSize = 9.sp)
                                    Text(customer.spend, color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class VipCustomer(val name: String, val email: String, val level: String, val spend: String)

@Composable
fun AdminOrderManageCard(order: Order, viewModel: FashionViewModel) {
    var expandedState by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = CharcoalDark)
            .background(CaviarBlack)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ORDER #MJ00${order.id}", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Client: ${order.customerName}", color = PlatinumWhite, fontSize = 12.sp)
                    Text("Total: ${order.totalAmount.toLuxuryPrice()}", color = PlatinumWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .clickable { expandedState = !expandedState }
                        .border(width = 0.5.dp, color = RoyalGold)
                        .background(CharcoalDark)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(order.status.uppercase(), color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (expandedState) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = CharcoalDark)
                Spacer(modifier = Modifier.height(10.dp))

                Text("Delivery Address:", color = SilverGray, fontSize = 10.sp)
                Text(order.address, color = PlatinumWhite, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(6.dp))

                Text("Items Acquired:", color = SilverGray, fontSize = 10.sp)
                Text(order.itemsSummary, color = PlatinumWhite, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(12.dp))

                // Adjust Status row options
                Text("DISPATCH LOGISTICS OPERATION", color = RoyalGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Placed", "Processing", "Delivered").forEach { stat ->
                        Box(
                            modifier = Modifier
                                .clickable {
                                    viewModel.updateOrderStatus(order.id, stat)
                                    expandedState = false
                                }
                                .border(width = 0.5.dp, color = if (order.status == stat) RoyalGold else MutedSlate)
                                .background(if (order.status == stat) RoyalGold.copy(0.12f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(stat.uppercase(), color = if (order.status == stat) RoyalGold else PlatinumWhite, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(title: String, score: String, caption: String, accentColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = CharcoalDark)
            .background(CaviarBlack)
            .padding(16.dp)
    ) {
        Text(title, color = SilverGray, fontSize = 10.sp, letterSpacing = 1.sp)
        Text(score, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.padding(vertical = 4.dp), fontFamily = FontFamily.Serif)
        Text(caption, color = SilverGray, fontSize = 11.sp)
    }
}

@Composable
fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PlatinumWhite,
    unfocusedTextColor = PlatinumWhite,
    focusedBorderColor = RoyalGold,
    unfocusedBorderColor = CharcoalDark,
    focusedLabelColor = RoyalGold,
    unfocusedLabelColor = SilverGray
)


// ==========================================
// MOCK FASHION REELS COMPONENT
// ==========================================
@Composable
fun LuxuryFashionReelsSection(viewModel: FashionViewModel, navController: NavController) {
    val context = LocalContext.current
    var showActiveReelDialog by remember { mutableStateOf<Product?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    ) {
        Text(
            text = "MJ REELS & STORIES",
            modifier = Modifier.padding(start = 16.dp, bottom = 12.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = PlatinumWhite,
                letterSpacing = 2.5.sp,
                fontSize = 14.sp
            )
        )

        val reelMockItems = listOf(
            ReelCard("https://images.unsplash.com/photo-1539109136881-3be0616acf4b?auto=format&fit=crop&q=80&w=400", "Amalfi Silk Slip Gown", "MJ Couture", "Graceful drapes swaying under sunset Capri skies. Bespoke silk construction."),
            ReelCard("https://images.unsplash.com/photo-1617137968427-85924c800a22?auto=format&fit=crop&q=80&w=400", "Royal Velvet Peak-Tuxedo", "MJ Essentials", "The crisp tailored lines and soft velvet reflection. Perfect black-tie posture."),
            ReelCard("https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&q=80&w=400", "Sartorial Gold-Monogram Loafers", "MJ Calzatura", "Florence handcrafted calfskin details. Real gold buckles.")
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(reelMockItems) { reel ->
                Box(
                    modifier = Modifier
                        .size(width = 145.dp, height = 240.dp)
                        .border(width = 0.5.dp, color = CharcoalDark)
                        .clickable {
                            val matchingProduct = viewModel.allProducts.value.find { it.name.equals(reel.productName, true) }
                            if (matchingProduct != null) {
                                showActiveReelDialog = matchingProduct
                            } else {
                                Toast.makeText(context, "Streaming high-definition video feed...", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    // backdrop
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(reel.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = reel.caption,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.75f
                    )

                    // shading
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, PitchBlack.copy(0.9f))
                                )
                            )
                    )

                    // Play icon indicators
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Trigger video reel integration",
                        tint = RoyalGold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(34.dp)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(reel.brand, color = RoyalGold, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            text = reel.caption,
                            color = PlatinumWhite,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }

    // Elegant full visual overlay playing simulated HD reels
    if (showActiveReelDialog != null) {
        val currReelProduct = showActiveReelDialog!!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
                .clickable { showActiveReelDialog = null }
        ) {
            // Fill image display as mock full-screen video player
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currReelProduct.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // overlay shading
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PitchBlack.copy(alpha = 0.5f), Color.Transparent, PitchBlack.copy(alpha = 0.85f))
                        )
                    )
            )

            // Close button overlay
            IconButton(
                onClick = { showActiveReelDialog = null },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .background(PitchBlack.copy(0.6f), CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close cinematic player", tint = PlatinumWhite)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(RoyalGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MJ", color = PitchBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(currReelProduct.brand, color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 2.sp)
                        Text("Active Collection lookbook", color = PlatinumWhite, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = currReelProduct.description,
                    color = PlatinumWhite,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Action panel triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.selectProduct(currReelProduct)
                            showActiveReelDialog = null
                            navController.navigate("product_details")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text("VIEW DETAILED PIECE", color = PitchBlack, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.toggleProductWishlist(currReelProduct)
                            Toast.makeText(context, "Added to VIP Wishlist.", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CharcoalDark),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(0.5.dp, RoyalGold),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = "Double Heart icon", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WISHLIST", color = PlatinumWhite)
                        }
                    }
                }
            }
        }
    }
}

data class ReelCard(
    val imageUrl: String,
    val productName: String,
    val brand: String,
    val caption: String
)


// ==========================================
// FLASH SALE TIMER COMPONENT
// ==========================================
@Composable
fun FlashSaleSection(viewModel: FashionViewModel, navController: NavController) {
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val discountedProducts = products.filter { it.originalPrice > it.price }

    var ticksRemaining by remember { mutableLongStateOf(14400) } // 4 hours in seconds
    LaunchedEffect(Unit) {
        while (ticksRemaining > 0) {
            delay(1000)
            ticksRemaining--
        }
    }

    val hrs = ticksRemaining / 3600
    val mins = (ticksRemaining % 3600) / 60
    val secs = ticksRemaining % 60
    val timerString = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Active reduction flash badge", tint = RoyalGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "GOLD ACCESS REDUCTION",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = PlatinumWhite,
                        letterSpacing = 2.sp,
                        fontSize = 13.sp
                    )
                )
            }

            // Beautiful count down timer label
            Box(
                modifier = Modifier
                    .background(CrimsonGold.copy(0.12f))
                    .border(width = 0.5.dp, color = CrimsonGold)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = timerString,
                    color = CrimsonGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        if (discountedProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No discounted products at the moment.", color = SilverGray, fontSize = 11.sp)
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(discountedProducts) { product ->
                    Box(
                        modifier = Modifier
                            .width(135.dp)
                            .border(width = 0.5.dp, color = CharcoalDark)
                            .background(CaviarBlack)
                            .clickable {
                                viewModel.selectProduct(product)
                                navController.navigate("product_details")
                            }
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(product.imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = product.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Reduction tag
                                val savings = (((product.originalPrice - product.price) / product.originalPrice) * 100).toInt()
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .background(CrimsonGold)
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text("SAVE $savings%", color = PlatinumWhite, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    product.name,
                                    color = PlatinumWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(product.price.toLuxuryPrice(), color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(product.originalPrice.toLuxuryPrice(), color = SilverGray, fontSize = 9.sp, textDecoration = TextDecoration.LineThrough)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// CENTRAL BOTTOM NAVIGATION COMPONENT
// ==========================================
@Composable
fun HomeScreenBottomBar(navController: NavController, currentRoute: String) {
    NavigationBar(
        containerColor = CaviarBlack,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = {
                if (currentRoute != "home") {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                    }
                }
            },
            icon = { Icon(imageVector = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home catalog tab") },
            label = { Text("ATELIER", letterSpacing = 1.sp, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PitchBlack,
                selectedTextColor = RoyalGold,
                indicatorColor = RoyalGold,
                unselectedIconColor = SilverGray,
                unselectedTextColor = SilverGray
            ),
            modifier = Modifier.testTag("nav_home_bar_item")
        )

        NavigationBarItem(
            selected = currentRoute == "cart",
            onClick = {
                if (currentRoute != "cart") {
                    navController.navigate("cart") {
                        popUpTo("home") { inclusive = false }
                    }
                }
            },
            icon = { Icon(imageVector = if (currentRoute == "cart") Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag, contentDescription = "Shopping lobby cart tab") },
            label = { Text("CART", letterSpacing = 1.sp, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PitchBlack,
                selectedTextColor = RoyalGold,
                indicatorColor = RoyalGold,
                unselectedIconColor = SilverGray,
                unselectedTextColor = SilverGray
            ),
            modifier = Modifier.testTag("nav_cart_bar_item")
        )

        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = {
                if (currentRoute != "profile") {
                    navController.navigate("profile") {
                        popUpTo("home") { inclusive = false }
                    }
                }
            },
            icon = { Icon(imageVector = if (currentRoute == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "VIP custom setting stats profile tab") },
            label = { Text("PORTFOLIO", letterSpacing = 1.sp, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PitchBlack,
                selectedTextColor = RoyalGold,
                indicatorColor = RoyalGold,
                unselectedIconColor = SilverGray,
                unselectedTextColor = SilverGray
            ),
            modifier = Modifier.testTag("nav_profile_bar_item")
        )
    }
}
