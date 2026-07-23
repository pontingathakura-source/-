package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ProductCard
import com.example.ui.theme.GoldPrimary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val isHindi = viewModel.userProfile.collectAsState().value?.savedLanguage == "HI"
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()

    var isListening by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Header Bar
        TopAppBar(
            title = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text(if (isHindi) "खोजें... कुर्ती, जींस, शर्ट" else "Search Kurti, Jeans, Shirt...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GoldPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, null)
                            }
                        } else {
                            IconButton(onClick = {
                                isListening = true
                                viewModel.setSearchQuery("Kurti") // Voice search simulation
                            }) {
                                Icon(
                                    Icons.Default.Mic,
                                    null,
                                    tint = if (isListening) GoldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        )

        // Recent Search Chips
        if (searchQuery.isBlank() && searchHistory.isNotEmpty()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isHindi) "हाल की खोजें" else "Recent Searches",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(searchHistory) { history ->
                        SuggestionChip(
                            onClick = { viewModel.setSearchQuery(history) },
                            label = { Text(history) }
                        )
                    }
                }
            }
        }

        // Popular Search Chips
        if (searchQuery.isBlank()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = if (isHindi) "लोकप्रिय खोजें 🔥" else "Popular Searches 🔥",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val popular = listOf("Silk Kurti", "Banarasi Saree", "Cotton Shirt", "Denim Jeans", "Perfume", "Blazer")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(popular) { pop ->
                        SuggestionChip(
                            onClick = { viewModel.setSearchQuery(pop) },
                            label = { Text(pop) }
                        )
                    }
                }
            }
        }

        // Advanced Filter Controls Bar
        val sortBy by viewModel.selectedSortBy.collectAsState()
        val inStockOnly by viewModel.inStockOnly.collectAsState()
        val brandFilter by viewModel.selectedBrandFilter.collectAsState()

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text("Filter & Sort Results", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = inStockOnly,
                        onClick = { viewModel.setInStockOnly(!inStockOnly) },
                        label = { Text(if (inStockOnly) "In Stock Only ✓" else "In Stock Only") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = Color.Black)
                    )
                }
                item {
                    FilterChip(
                        selected = sortBy == "Price: Low to High",
                        onClick = { viewModel.setSortBy(if (sortBy == "Price: Low to High") "Default" else "Price: Low to High") },
                        label = { Text("Price: Low → High") }
                    )
                }
                item {
                    FilterChip(
                        selected = sortBy == "Price: High to Low",
                        onClick = { viewModel.setSortBy(if (sortBy == "Price: High to Low") "Default" else "Price: High to Low") },
                        label = { Text("Price: High → Low") }
                    )
                }
                item {
                    FilterChip(
                        selected = sortBy == "Rating",
                        onClick = { viewModel.setSortBy(if (sortBy == "Rating") "Default" else "Rating") },
                        label = { Text("Highest Rated ★") }
                    )
                }
                item {
                    FilterChip(
                        selected = brandFilter == "Crazy Luxury",
                        onClick = { viewModel.setBrandFilter(if (brandFilter == "Crazy Luxury") "All" else "Crazy Luxury") },
                        label = { Text("Crazy Luxury Brand") }
                    )
                }
            }
        }

        // Voice Search Modal Simulation
        if (isListening) {
            AlertDialog(
                onDismissRequest = { isListening = false },
                title = { Text("🎙️ Voice Search Active", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        CircularProgressIndicator(color = GoldPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Speak now in Hindi or English...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("\"Kurti\", \"Denim Jeans\", \"Silk Saree\"", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isListening = false
                            viewModel.setSearchQuery("Kurti")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                    ) {
                        Text("Search 'Kurti'")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isListening = false }) { Text("Cancel") }
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Results
        if (searchQuery.isNotBlank()) {
            Text(
                text = "${filteredProducts.size} ${if (isHindi) "परिणाम मिले" else "Results Found"}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts.chunked(2)) { rowProducts ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowProducts.forEach { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = wishlistIds.contains(product.id),
                                isHindi = isHindi,
                                onClick = { viewModel.selectProduct(product) },
                                onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                                onAddToCart = {
                                    viewModel.addToCart(
                                        product,
                                        product.sizes.firstOrNull() ?: "Free",
                                        product.colors.firstOrNull() ?: "Default"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
