package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ProductCategory
import com.example.data.model.SortOption
import com.example.ui.components.BrandLogo
import com.example.ui.components.CartHeaderButton
import com.example.ui.components.GlassCard
import com.example.ui.components.ProtocolMarqueeStrip
import com.example.ui.components.RoboCoreFooter
import com.example.ui.components.StatusPill
import com.example.ui.components.WishlistHeaderButton
import com.example.ui.components.cyberGridBackground
import com.example.ui.theme.MonoTypography
import com.example.ui.viewmodel.StoreUiState
import kotlinx.coroutines.launch

@Composable
fun StorefrontScreen(
    uiState: StoreUiState,
    isMedium: Boolean,
    isExpanded: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onCategoryToggle: (ProductCategory) -> Unit,
    onResetFilters: () -> Unit,
    onSortOptionSelect: (SortOption) -> Unit,
    onOpenProduct: (String) -> Unit,
    onPreviewFeatured3D: () -> Unit,
    onOpenDatasheetDocs: () -> Unit,
    onQuickAdd: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenWishlistSheet: () -> Unit,
    onOpenCart: () -> Unit,
    onSubscribeNewsletter: (String) -> Unit,
    onResetNewsletterError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val horizontalPad = if (isExpanded) 24.dp else 16.dp
    val gridColumns = when {
        isExpanded -> 3
        isMedium -> 2
        else -> 1
    }
    val primaryGlow = MaterialTheme.colorScheme.primary
    val catalogIndex = 2 // 0 = Hero, 1 = Subsystems, 2 = Featured Header

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberGridBackground(cellSize = if (isExpanded) 48.dp else 40.dp)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow.copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width * 0.9f
                    )
                )
            }
    ) {
        StorefrontStickyHeader(
            searchQuery = uiState.searchQuery,
            selectedCategory = uiState.selectedCategory,
            wishlistCount = uiState.wishlistIds.size,
            cartItemCount = uiState.cartItemCount,
            isExpanded = isExpanded,
            onLogoClick = { scope.launch { listState.animateScrollToItem(0) } },
            onSearchQueryChange = onSearchQueryChange,
            onSearchSubmit = { scope.launch { listState.animateScrollToItem(catalogIndex) } },
            onNavCategoryClick = { category ->
                onCategoryToggle(category)
                scope.launch { listState.animateScrollToItem(catalogIndex) }
            },
            onOpenWishlist = onOpenWishlistSheet,
            onOpenCart = onOpenCart
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("storefront_list"),
            verticalArrangement = Arrangement.spacedBy(if (isExpanded) 36.dp else 28.dp)
        ) {
            item(key = "hero") {
                CenteredSection(
                    isExpanded = isExpanded,
                    modifier = Modifier.padding(
                        start = horizontalPad,
                        end = horizontalPad,
                        top = if (isExpanded) 28.dp else 20.dp
                    )
                ) {
                    HeroSection(
                        isExpanded = isExpanded,
                        onExploreClick = { scope.launch { listState.animateScrollToItem(catalogIndex) } },
                        onPreview3DClick = onPreviewFeatured3D
                    )
                }
            }

            item(key = "subsystems") {
                CenteredSection(
                    isExpanded = isExpanded,
                    modifier = Modifier.padding(horizontal = horizontalPad)
                ) {
                    SubsystemsSection(
                        selectedCategory = uiState.selectedCategory,
                        isExpanded = isExpanded,
                        onCategoryClick = { category ->
                            onCategoryToggle(category)
                            scope.launch { listState.animateScrollToItem(catalogIndex) }
                        },
                        onResetFilters = onResetFilters
                    )
                }
            }

            item(key = "catalog_header") {
                CenteredSection(
                    isExpanded = isExpanded,
                    modifier = Modifier.padding(horizontal = horizontalPad)
                ) {
                    CatalogHeaderRow(
                        visibleCount = uiState.filteredProducts.size,
                        selectedCategory = uiState.selectedCategory,
                        searchQuery = uiState.searchQuery,
                        sortOption = uiState.sortOption,
                        isExpanded = isExpanded,
                        onResetFilters = onResetFilters,
                        onSortOptionSelect = onSortOptionSelect
                    )
                }
            }

            if (uiState.filteredProducts.isEmpty()) {
                item(key = "empty_catalog") {
                    CenteredSection(
                        isExpanded = isExpanded,
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    ) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().testTag("empty_catalog_state"),
                            contentPadding = PaddingValues(28.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SearchOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(R.string.empty_catalog_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.empty_catalog_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onResetFilters,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("reset_filters_button"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                                ) {
                                    Text(stringResource(R.string.action_reset_filters))
                                }
                            }
                        }
                    }
                }
            } else if (gridColumns == 1) {
                items(
                    items = uiState.filteredProducts,
                    key = { it.id }
                ) { product ->
                    Box(modifier = Modifier.padding(horizontal = horizontalPad)) {
                        ProductCatalogCard(
                            product = product,
                            isWishlisted = product.id in uiState.wishlistIds,
                            isRecentlyAdded = product.id in uiState.recentlyAddedProductIds,
                            isGridCard = false,
                            onOpenProduct = { onOpenProduct(product.id) },
                            onQuickAdd = { onQuickAdd(product.id) },
                            onToggleWishlist = { onToggleWishlist(product.id) }
                        )
                    }
                }
            } else {
                val rows = uiState.filteredProducts.chunked(gridColumns)
                items(
                    items = rows,
                    key = { chunk -> chunk.joinToString("_") { it.id } }
                ) { chunk ->
                    CenteredSection(
                        isExpanded = isExpanded,
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            chunk.forEach { product ->
                                ProductCatalogCard(
                                    product = product,
                                    isWishlisted = product.id in uiState.wishlistIds,
                                    isRecentlyAdded = product.id in uiState.recentlyAddedProductIds,
                                    isGridCard = true,
                                    onOpenProduct = { onOpenProduct(product.id) },
                                    onQuickAdd = { onQuickAdd(product.id) },
                                    onToggleWishlist = { onToggleWishlist(product.id) },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                            repeat(gridColumns - chunk.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "marquee") {
                ProtocolMarqueeStrip(isExpanded = isExpanded)
            }

            if (isExpanded) {
                item(key = "feature_band") {
                    CenteredSection(
                        isExpanded = true,
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    ) {
                        FeatureHighlightsBand()
                    }
                }
            }

            item(key = "footer") {
                RoboCoreFooter(
                    newsletterState = uiState.newsletterState,
                    onSubscribe = onSubscribeNewsletter,
                    onResetError = onResetNewsletterError,
                    onOpenDatasheetDocs = onOpenDatasheetDocs,
                    isExpanded = isExpanded,
                    applyNavigationBarsPadding = true
                )
            }
        }
    }
}

@Composable
private fun CenteredSection(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(modifier = Modifier.fillMaxWidth().widthIn(max = if (isExpanded) 1312.dp else 720.dp)) {
            content()
        }
    }
}

@Composable
private fun StorefrontStickyHeader(
    searchQuery: String,
    selectedCategory: ProductCategory?,
    wishlistCount: Int,
    cartItemCount: Int,
    isExpanded: Boolean,
    onLogoClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onNavCategoryClick: (ProductCategory) -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenCart: () -> Unit
) {
    val outline = MaterialTheme.colorScheme.outline
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(outline, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            },
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandLogo(onClick = onLogoClick, isExpanded = isExpanded)

                if (isExpanded) {
                    Spacer(modifier = Modifier.width(16.dp))
                    StorefrontSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        onSearchSubmit = onSearchSubmit,
                        modifier = Modifier.weight(1f).widthIn(max = 420.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductCategory.entries.forEach { category ->
                            val isSelected = selectedCategory == category
                            Text(
                                text = category.labelMobile,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(role = Role.Button) { onNavCategoryClick(category) }
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    WishlistHeaderButton(badgeCount = wishlistCount, onClick = onOpenWishlist)
                    CartHeaderButton(
                        itemCount = cartItemCount,
                        onClick = onOpenCart,
                        showLabel = isExpanded
                    )
                }
            }

            if (!isExpanded) {
                StorefrontSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onSearchSubmit = onSearchSubmit
                )
            }
        }
    }
}

@Composable
private fun SubsystemsSection(
    selectedCategory: ProductCategory?,
    isExpanded: Boolean,
    onCategoryClick: (ProductCategory) -> Unit,
    onResetFilters: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(
                        if (isExpanded) R.string.section_subsystems_expanded else R.string.section_subsystems
                    ),
                    style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isExpanded) {
                    Text(
                        text = stringResource(R.string.section_subsystems_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selectedCategory != null || isExpanded) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onResetFilters)
                        .testTag("show_all_parts_button"),
                    contentAlignment = Alignment.Center
                ) {
                    StatusPill(
                        text = stringResource(R.string.action_show_all),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(6.dp)
                    )
                }
            }
        }

        val categories = ProductCategory.entries
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                categories.forEach { category ->
                    SubsystemBentoCard(
                        category = category,
                        selected = selectedCategory == category,
                        isExpanded = true,
                        onClick = { onCategoryClick(category) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { category ->
                            SubsystemBentoCard(
                                category = category,
                                selected = selectedCategory == category,
                                isExpanded = false,
                                onClick = { onCategoryClick(category) },
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogHeaderRow(
    visibleCount: Int,
    selectedCategory: ProductCategory?,
    searchQuery: String,
    sortOption: SortOption,
    isExpanded: Boolean,
    onResetFilters: () -> Unit,
    onSortOptionSelect: (SortOption) -> Unit
) {
    var sortMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val hasActiveFilter = selectedCategory != null || searchQuery.isNotBlank()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(
                    if (isExpanded) R.string.section_featured_expanded else R.string.section_featured_parts
                ),
                style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isExpanded) {
                Text(
                    text = if (visibleCount == 1) stringResource(R.string.catalog_status_single)
                    else stringResource(R.string.catalog_status_format, visibleCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isExpanded) {
            Box {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.DropdownList) { sortMenuExpanded = true }
                        .testTag("sort_dropdown_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sort_label),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = sortOptionLabel(sortOption),
                                style = MonoTypography.small,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = sortOptionLabel(option),
                                    style = MonoTypography.small,
                                    color = if (option == sortOption) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                onSortOptionSelect(option)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasActiveFilter) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onResetFilters)
                            .testTag("clear_filter_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        StatusPill(
                            text = stringResource(R.string.action_clear_filter),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            leadingIcon = Icons.Outlined.Close
                        )
                    }
                }
                Text(
                    text = if (visibleCount == 1) stringResource(R.string.catalog_sku_single)
                    else stringResource(R.string.catalog_skus_format, visibleCount),
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("catalog_sku_count")
                )
            }
        }
    }
}

@Composable
private fun sortOptionLabel(option: SortOption): String = when (option) {
    SortOption.POPULAR -> stringResource(R.string.sort_popular)
    SortOption.PRICE_LOW_TO_HIGH -> stringResource(R.string.sort_price_low)
    SortOption.PRICE_HIGH_TO_LOW -> stringResource(R.string.sort_price_high)
    SortOption.RATING -> stringResource(R.string.sort_rating)
}

@Composable
private fun FeatureHighlightsBand() {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FeatureHighlightCard(
            icon = Icons.Outlined.ViewInAr,
            title = stringResource(R.string.feature_1_title),
            body = stringResource(R.string.feature_1_body),
            crimson = false,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
        FeatureHighlightCard(
            icon = Icons.Outlined.Description,
            title = stringResource(R.string.feature_2_title),
            body = stringResource(R.string.feature_2_body),
            crimson = false,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
        FeatureHighlightCard(
            icon = Icons.Outlined.LocalShipping,
            title = stringResource(R.string.feature_3_title),
            body = stringResource(R.string.feature_3_body),
            crimson = true,
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
    }
}

@Composable
private fun FeatureHighlightCard(
    icon: ImageVector,
    title: String,
    body: String,
    crimson: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (crimson) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val container = if (crimson) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    GlassCard(modifier = modifier, contentPadding = PaddingValues(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(container)
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
