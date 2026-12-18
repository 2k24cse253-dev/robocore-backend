package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Product
import com.example.ui.components.BorderedHeaderIconButton
import com.example.ui.components.BrandLogo
import com.example.ui.components.CartHeaderButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.components.HardwareImage
import com.example.ui.components.InStockPill
import com.example.ui.components.PinoutFullscreenDialog
import com.example.ui.components.QuantityStepper
import com.example.ui.components.RoboCoreFooter
import com.example.ui.components.SchematicPinoutDiagram
import com.example.ui.components.SpecChip
import com.example.ui.components.StatusPill
import com.example.ui.components.WishlistHeaderButton
import com.example.ui.components.cyberGridBackground
import com.example.ui.theme.MonoTypography
import com.example.ui.theme.RoboCoreThemeExtras
import com.example.ui.viewmodel.NewsletterState
import com.example.util.formatInr
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ProductDetailScreen(
    product: Product,
    isWishlisted: Boolean,
    wishlistCount: Int,
    cartItemCount: Int,
    isExpanded: Boolean,
    initialTabPinout: Boolean,
    newsletterState: NewsletterState,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onOpenCategory: () -> Unit,
    onToggleWishlist: () -> Unit,
    onOpenWishlistSheet: () -> Unit,
    onOpenCart: () -> Unit,
    onAddToCart: (Int) -> Unit,
    onSubscribeNewsletter: (String) -> Unit,
    onResetNewsletterError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quantity by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var showAddedConfirmation by rememberSaveable(product.id) { mutableStateOf(false) }
    var addedQuantitySnapshot by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var showPinoutTab by rememberSaveable(product.id, initialTabPinout) { mutableStateOf(initialTabPinout) }
    var showPinoutDialog by rememberSaveable(product.id) { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val outline = MaterialTheme.colorScheme.outline

    LaunchedEffect(initialTabPinout) {
        if (initialTabPinout) {
            delay(120)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    LaunchedEffect(showAddedConfirmation) {
        if (showAddedConfirmation) {
            delay(950)
            showAddedConfirmation = false
        }
    }

    val unitPrice = product.unitPriceForQuantity(quantity)
    val lineTotal = unitPrice * quantity

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberGridBackground(cellSize = if (isExpanded) 48.dp else 40.dp)
    ) {
        // Contextual sticky header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(outline, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                },
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = if (isExpanded) 24.dp else 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isExpanded) {
                    BrandLogo(onClick = onGoHome, isExpanded = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        WishlistHeaderButton(badgeCount = wishlistCount, onClick = onOpenWishlistSheet)
                        CartHeaderButton(itemCount = cartItemCount, onClick = onOpenCart, showLabel = true)
                    }
                } else {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BorderedHeaderIconButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onBack,
                            modifier = Modifier.testTag("pdp_back_button")
                        )
                        Text(
                            text = product.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BorderedHeaderIconButton(
                            icon = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_toggle_wishlist, product.titleMobile),
                            onClick = onToggleWishlist,
                            tint = if (isWishlisted) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("pdp_wishlist_button")
                        )
                        CartHeaderButton(itemCount = cartItemCount, onClick = onOpenCart)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .testTag("pdp_scroll"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isExpanded) 1312.dp else 720.dp)
                    .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = if (isExpanded) 24.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (isExpanded) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.breadcrumb_storefront),
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable(onClick = onGoHome)
                        )
                        Text("/", style = MonoTypography.small, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = product.category.labelMobile,
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable(onClick = onOpenCategory)
                        )
                        Text("/", style = MonoTypography.small, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = product.titleFull,
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CadModelViewerCard(
                            product = product,
                            isExpanded = true,
                            modifier = Modifier.weight(0.58f)
                        )
                        GlassCard(
                            modifier = Modifier.weight(0.42f),
                            contentPadding = PaddingValues(24.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                ProductSummaryContent(
                                    product = product,
                                    quantity = quantity,
                                    isWishlisted = isWishlisted,
                                    isExpanded = true,
                                    onToggleWishlist = onToggleWishlist
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    QuantityStepper(
                                        quantity = quantity,
                                        onDecrement = { quantity = (quantity - 1).coerceAtLeast(1) },
                                        onIncrement = { quantity = (quantity + 1).coerceAtMost(99) },
                                        testTagPrefix = "pdp_qty"
                                    )
                                    GlowingPrimaryButton(
                                        text = if (showAddedConfirmation) {
                                            stringResource(R.string.action_added_qty, addedQuantitySnapshot)
                                        } else {
                                            stringResource(R.string.cta_add_to_cart)
                                        },
                                        leadingIcon = if (showAddedConfirmation) Icons.Outlined.Check
                                        else Icons.Outlined.AddShoppingCart,
                                        onClick = {
                                            addedQuantitySnapshot = quantity
                                            showAddedConfirmation = true
                                            onAddToCart(quantity)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pdp_add_to_cart_button")
                                    )
                                }
                            }
                        }
                    }
                } else {
                    CadModelViewerCard(product = product, isExpanded = false)
                    ProductSummaryContent(
                        product = product,
                        quantity = quantity,
                        isWishlisted = isWishlisted,
                        isExpanded = false,
                        onToggleWishlist = onToggleWishlist
                    )
                }

                TabbedSpecsPinoutCard(
                    product = product,
                    showPinoutTab = showPinoutTab,
                    isExpanded = isExpanded,
                    onSelectTab = { showPinoutTab = it },
                    onOpenPinoutFullscreen = { showPinoutDialog = true }
                )

                if (!isExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (isExpanded) {
                RoboCoreFooter(
                    newsletterState = newsletterState,
                    onSubscribe = onSubscribeNewsletter,
                    onResetError = onResetNewsletterError,
                    onOpenDatasheetDocs = { showPinoutTab = true },
                    isExpanded = true,
                    applyNavigationBarsPadding = true
                )
            }
        }

        if (!isExpanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(outline, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                    },
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityStepper(
                        quantity = quantity,
                        onDecrement = { quantity = (quantity - 1).coerceAtLeast(1) },
                        onIncrement = { quantity = (quantity + 1).coerceAtMost(99) },
                        testTagPrefix = "pdp_qty"
                    )
                    GlowingPrimaryButton(
                        text = if (showAddedConfirmation) {
                            stringResource(R.string.action_added_qty, addedQuantitySnapshot)
                        } else {
                            stringResource(R.string.cta_add_to_cart_price, formatInr(lineTotal))
                        },
                        leadingIcon = if (showAddedConfirmation) Icons.Outlined.Check
                        else Icons.Outlined.AddShoppingCart,
                        onClick = {
                            addedQuantitySnapshot = quantity
                            showAddedConfirmation = true
                            onAddToCart(quantity)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pdp_add_to_cart_button")
                    )
                }
            }
        }
    }

    if (showPinoutDialog) {
        PinoutFullscreenDialog(
            product = product,
            onDismiss = { showPinoutDialog = false }
        )
    }
}

@Composable
private fun CadModelViewerCard(
    product: Product,
    isExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    var yaw by rememberSaveable(product.id) { mutableFloatStateOf(0f) }
    var zoomed by rememberSaveable(product.id) { mutableStateOf(false) }
    var wireframe by rememberSaveable(product.id) { mutableStateOf(false) }
    var autoOrbit by rememberSaveable(product.id) { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "pdp_orbit")
    val orbitValue by transition.animateFloat(
        initialValue = -26f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pdp_orbit_val"
    )
    val effectiveYaw = if (autoOrbit) orbitValue else yaw
    val animatedScale by animateFloatAsState(
        targetValue = if (zoomed) 1.22f else 1f,
        animationSpec = tween(durationMillis = 250),
        label = "pdp_zoom"
    )
    val density = LocalDensity.current.density
    val wireframeColor = RoboCoreThemeExtras.colors.wireframe
    val spotlight = MaterialTheme.colorScheme.primary

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(if (isExpanded) 24.dp else 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = stringResource(
                            if (isExpanded) R.string.badge_3d_cad_viewport else R.string.badge_3d_cad
                        ),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = MaterialTheme.colorScheme.outline
                    )
                    if (isExpanded) {
                        StatusPill(
                            text = product.revision,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isExpanded) {
                        ViewerToggleButton(
                            icon = Icons.Outlined.Autorenew,
                            label = stringResource(R.string.label_orbit),
                            contentDescription = stringResource(R.string.cd_orbit),
                            active = autoOrbit,
                            onClick = { autoOrbit = !autoOrbit },
                            modifier = Modifier.testTag("pdp_orbit_button")
                        )
                    }
                    ViewerToggleButton(
                        icon = if (zoomed) Icons.Outlined.ZoomOut else Icons.Outlined.ZoomIn,
                        label = if (isExpanded) stringResource(R.string.label_zoom) else null,
                        contentDescription = stringResource(R.string.cd_zoom),
                        active = zoomed,
                        onClick = { zoomed = !zoomed },
                        modifier = Modifier.testTag("pdp_zoom_button")
                    )
                    ViewerToggleButton(
                        icon = Icons.Outlined.GridOn,
                        label = if (isExpanded) stringResource(R.string.label_wireframe) else null,
                        contentDescription = stringResource(R.string.cd_wireframe),
                        active = wireframe,
                        onClick = { wireframe = !wireframe },
                        modifier = Modifier.testTag("pdp_wireframe_button")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isExpanded) 360.dp else 224.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            autoOrbit = false
                            yaw = (yaw + dragAmount * 0.2f).coerceIn(-30f, 30f)
                        }
                    }
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(spotlight.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.maxDimension * 0.55f
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                HardwareImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.titleFull,
                    fallbackIcon = categoryIcon(product.category),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isExpanded) 310.dp else 180.dp)
                        .padding(16.dp)
                        .graphicsLayer {
                            rotationY = effectiveYaw
                            scaleX = animatedScale
                            scaleY = animatedScale
                            cameraDistance = 12f * density
                        }
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = wireframe,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180)),
                    modifier = Modifier.matchParentSize()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 20.dp.toPx()
                        var x = 0f
                        while (x <= size.width) {
                            drawLine(wireframeColor, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                            x += step
                        }
                        var y = 0f
                        while (y <= size.height) {
                            drawLine(wireframeColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            y += step
                        }
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(if (isExpanded) R.string.label_axis_yaw else R.string.label_yaw),
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = effectiveYaw,
                    onValueChange = {
                        autoOrbit = false
                        yaw = it
                    },
                    valueRange = -30f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pdp_yaw_slider")
                )
                Text(
                    text = "${effectiveYaw.roundToInt()}°",
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(38.dp).testTag("pdp_yaw_readout")
                )
            }
        }
    }
}

@Composable
private fun ViewerToggleButton(
    icon: ImageVector,
    label: String?,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val border = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
    val fg = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    if (label == null) {
        IconButton(onClick = onClick, modifier = modifier) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Switch, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
                Text(text = label, style = MonoTypography.small, color = fg)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductSummaryContent(
    product: Product,
    quantity: Int,
    isWishlisted: Boolean,
    isExpanded: Boolean,
    onToggleWishlist: () -> Unit
) {
    val bulkActive = quantity >= 10
    val activePrice = product.unitPriceForQuantity(quantity)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.sku_format, product.sku),
                style = MonoTypography.small,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            InStockPill(units = if (isExpanded) product.stockUnits else null)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = product.titleFull,
                style = if (isExpanded) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (isExpanded) {
                IconButton(onClick = onToggleWishlist) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_toggle_wishlist, product.titleFull),
                        tint = if (isWishlisted) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isExpanded) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = product.rating.toString(),
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.reviews_format, product.reviewCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = product.summaryExpanded,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                product.detailChips.forEach { SpecChip(text = it) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = formatInr(activePrice),
                    style = MonoTypography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (bulkActive) stringResource(R.string.bulk_applied_note)
                    else stringResource(R.string.bulk_price_unit_format, formatInr(product.bulkPriceInr)),
                    style = MonoTypography.small,
                    color = if (bulkActive) RoboCoreThemeExtras.colors.success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatInr(activePrice),
                    style = MonoTypography.displayMobile,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (bulkActive) stringResource(R.string.bulk_applied_note)
                    else stringResource(R.string.bulk_price_format, formatInr(product.bulkPriceInr)),
                    style = MonoTypography.small,
                    color = if (bulkActive) RoboCoreThemeExtras.colors.success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = product.summaryMobile,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                product.detailChips.take(3).forEach { SpecChip(text = it) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TabbedSpecsPinoutCard(
    product: Product,
    showPinoutTab: Boolean,
    isExpanded: Boolean,
    onSelectTab: (Boolean) -> Unit,
    onOpenPinoutFullscreen: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(if (isExpanded) 24.dp else 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DocTabButton(
                    label = stringResource(
                        if (isExpanded) R.string.tab_specifications_expanded else R.string.tab_specifications
                    ),
                    selected = !showPinoutTab,
                    onClick = { onSelectTab(false) },
                    modifier = Modifier
                        .then(if (isExpanded) Modifier else Modifier.weight(1f))
                        .testTag("tab_specifications")
                )
                DocTabButton(
                    label = stringResource(R.string.tab_pinout),
                    selected = showPinoutTab,
                    onClick = { onSelectTab(true) },
                    modifier = Modifier
                        .then(if (isExpanded) Modifier else Modifier.weight(1f))
                        .testTag("tab_pinout")
                )
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            if (!showPinoutTab) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isExpanded) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.table_col_parameter),
                                style = MonoTypography.small,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.28f)
                            )
                            Text(
                                text = stringResource(R.string.table_col_spec),
                                style = MonoTypography.small,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.36f)
                            )
                            Text(
                                text = stringResource(R.string.table_col_notes),
                                style = MonoTypography.small,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.36f)
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }

                    val rows = if (isExpanded) product.specs else product.specs.take(4)
                    rows.forEachIndexed { index, spec ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        if (isExpanded) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = spec.parameterExpanded,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(0.28f)
                                )
                                Text(
                                    text = spec.valueExpanded,
                                    style = MonoTypography.medium,
                                    color = if (spec.highlightCyan) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(0.36f)
                                )
                                Text(
                                    text = spec.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(0.36f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = spec.parameterMobile,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text(
                                    text = spec.valueMobile,
                                    style = MonoTypography.medium,
                                    color = if (spec.highlightCyan) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            } else {
                val diagramBlock: @Composable (Modifier) -> Unit = { boxMod ->
                    Box(
                        modifier = boxMod
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .clickable(role = Role.Image, onClick = onOpenPinoutFullscreen)
                            .padding(8.dp)
                            .testTag("pinout_diagram_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        val url = product.pinoutImageUrl
                        if (url != null) {
                            HardwareImage(
                                imageUrl = url,
                                contentDescription = stringResource(R.string.cd_pinout_image, product.titleFull),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth().height(if (isExpanded) 320.dp else 210.dp)
                            )
                        } else {
                            SchematicPinoutDiagram(product = product)
                        }
                    }
                }

                if (isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        diagramBlock(Modifier.weight(0.58f))
                        Column(
                            modifier = Modifier.weight(0.42f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = product.pinoutTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = product.pinoutSummaryExpanded,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PinoutBadgeRow(product = product)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        diagramBlock(Modifier)
                        Text(
                            text = product.pinoutSummaryMobile,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PinoutBadgeRow(product = product)
                        Text(
                            text = stringResource(R.string.pinout_tap_hint),
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PinoutBadgeRow(product: Product) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        product.pinoutBadges.forEach { (label, isCrimson) ->
            StatusPill(
                text = label,
                containerColor = if (isCrimson) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (isCrimson) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
                borderColor = if (isCrimson) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
private fun DocTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
