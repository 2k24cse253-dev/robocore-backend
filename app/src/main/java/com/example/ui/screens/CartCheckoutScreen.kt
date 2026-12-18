package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.PaymentMethod
import com.example.ui.components.BorderedHeaderIconButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.components.HardwareImage
import com.example.ui.components.QuantityStepper
import com.example.ui.components.StatusPill
import com.example.ui.components.cyberGridBackground
import com.example.ui.theme.MonoTypography
import com.example.ui.theme.RoboCoreThemeExtras
import com.example.ui.viewmodel.StoreUiState
import com.example.util.formatInr

@Composable
fun CartCheckoutScreen(
    uiState: StoreUiState,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onIncrementItem: (String, Int) -> Unit,
    onDecrementItem: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onEditAddress: () -> Unit,
    onGstinChange: (String) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    CartCheckoutPanel(
        uiState = uiState,
        isDrawerMode = false,
        onDismiss = onBack,
        onOpenProduct = onOpenProduct,
        onIncrementItem = onIncrementItem,
        onDecrementItem = onDecrementItem,
        onRemoveItem = onRemoveItem,
        onEditAddress = onEditAddress,
        onGstinChange = onGstinChange,
        onSelectPayment = onSelectPayment,
        onPlaceOrder = onPlaceOrder,
        modifier = modifier
            .fillMaxSize()
            .cyberGridBackground(cellSize = 40.dp)
    )
}

@Composable
fun CartCheckoutPanel(
    uiState: StoreUiState,
    isDrawerMode: Boolean,
    onDismiss: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onIncrementItem: (String, Int) -> Unit,
    onDecrementItem: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onEditAddress: () -> Unit,
    onGstinChange: (String) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outline = MaterialTheme.colorScheme.outline
    val itemCount = uiState.cartItemCount
    val countLabel = when {
        isDrawerMode -> itemCount.toString()
        itemCount == 1 -> stringResource(R.string.cart_item_badge_single)
        else -> stringResource(R.string.cart_items_badge_format, itemCount)
    }

    Column(modifier = modifier) {
        // Contextual Top Header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(outline, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                },
            color = if (isDrawerMode) MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f)
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = if (isDrawerMode) 20.dp else 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isDrawerMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.title_hardware_cart),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            text = countLabel,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        )
                    }
                    BorderedHeaderIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cart_close_button")
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BorderedHeaderIconButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onDismiss,
                            modifier = Modifier.testTag("cart_back_button")
                        )
                        Text(
                            text = stringResource(R.string.title_hardware_cart),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    StatusPill(
                        text = countLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        modifier = Modifier.padding(end = 4.dp).testTag("cart_header_count")
                    )
                }
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isDrawerMode) 500.dp else 680.dp)
                    .testTag("cart_list"),
                contentPadding = PaddingValues(
                    horizontal = if (isDrawerMode) 20.dp else 16.dp,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.isCartReady && uiState.cartItems.isEmpty()) {
                    item(key = "empty_cart") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().testTag("empty_cart_state"),
                            contentPadding = PaddingValues(28.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingCart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(R.string.empty_cart_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.empty_cart_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("browse_components_button"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(stringResource(R.string.cta_browse_components))
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.cartItems,
                        key = { it.product.id }
                    ) { line ->
                        CartLineItemCard(
                            line = line,
                            isDrawerMode = isDrawerMode,
                            onOpenProduct = { onOpenProduct(line.product.id) },
                            onIncrement = { onIncrementItem(line.product.id, line.quantity) },
                            onDecrement = { onDecrementItem(line.product.id, line.quantity) },
                            onRemove = { onRemoveItem(line.product.id) }
                        )
                    }
                }

                item(key = "shipping_card") {
                    Spacer(modifier = Modifier.height(2.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (isDrawerMode) MaterialTheme.colorScheme.surfaceContainerLow
                        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(if (isDrawerMode) 8.dp else 16.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 2.dp).size(18.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = uiState.shippingAddress,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(
                                            if (isDrawerMode) R.string.shipping_badge_expanded
                                            else R.string.shipping_badge_mobile
                                        ),
                                        style = MonoTypography.small,
                                        color = RoboCoreThemeExtras.colors.success
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(role = Role.Button, onClick = onEditAddress)
                                    .testTag("edit_address_button"),
                                contentAlignment = Alignment.TopEnd
                            ) {
                                Text(
                                    text = stringResource(R.string.action_edit),
                                    style = MonoTypography.small,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "gstin_input") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(
                                if (isDrawerMode) R.string.label_gstin_expanded else R.string.label_gstin_mobile
                            ),
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isDrawerMode) MaterialTheme.colorScheme.surfaceContainerLow
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    1.dp,
                                    if (uiState.showGstinError) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.gstinInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.placeholder_gstin),
                                    style = MonoTypography.medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                            BasicTextField(
                                value = uiState.gstinInput,
                                onValueChange = onGstinChange,
                                singleLine = true,
                                textStyle = MonoTypography.medium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    imeAction = ImeAction.Done
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gstin_input")
                            )
                        }
                        if (uiState.showGstinError) {
                            Text(
                                text = stringResource(R.string.error_gstin_invalid),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                item(key = "payment_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_payment_method),
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PaymentMethod.entries.forEach { method ->
                                val selected = uiState.selectedPaymentMethod == method
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(role = Role.RadioButton) { onSelectPayment(method) }
                                        .testTag("payment_${method.id}"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                        else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isDrawerMode) method.labelFull else method.labelShort,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Checkout Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(outline, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                },
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = if (isDrawerMode) 20.dp else 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isDrawerMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_subtotal_incl_gst),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(uiState.cartTotalInr),
                            style = MonoTypography.medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_shipping_express),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.label_free),
                            style = MonoTypography.small,
                            color = RoboCoreThemeExtras.colors.success
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (isDrawerMode) R.string.label_total_payable else R.string.label_total_incl_gst
                        ),
                        style = if (isDrawerMode) MaterialTheme.typography.labelLarge
                        else MaterialTheme.typography.bodyMedium,
                        color = if (isDrawerMode) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(uiState.cartTotalInr),
                        style = MonoTypography.large.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("cart_total_amount")
                    )
                }

                GlowingPrimaryButton(
                    text = stringResource(R.string.cta_place_order_format, formatInr(uiState.cartTotalInr)),
                    leadingIcon = Icons.Outlined.Lock,
                    enabled = uiState.cartItems.isNotEmpty() && !uiState.isPlacingOrder,
                    onClick = onPlaceOrder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("place_order_button")
                )
            }
        }
    }
}

@Composable
private fun CartLineItemCard(
    line: CartLineItem,
    isDrawerMode: Boolean,
    onOpenProduct: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${line.product.id}"),
        containerColor = if (isDrawerMode) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f)
        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f),
        borderColor = if (isDrawerMode) MaterialTheme.colorScheme.outlineVariant
        else MaterialTheme.colorScheme.outline,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (isDrawerMode) 64.dp else 58.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenProduct)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                HardwareImage(
                    imageUrl = line.product.imageUrl,
                    contentDescription = line.product.titleMobile,
                    fallbackIcon = categoryIcon(line.product.category),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProduct),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = line.product.titleMobile,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                R.string.cart_qty_sku_format,
                                line.quantity,
                                line.product.sku
                            ),
                            style = MonoTypography.small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("cart_remove_${line.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.cd_remove_item, line.product.titleMobile),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityStepper(
                        quantity = line.quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        minValue = 1,
                        compactVisual = true,
                        testTagPrefix = "cart_qty_${line.product.id}"
                    )
                    Text(
                        text = formatInr(line.lineTotalInr),
                        style = MonoTypography.medium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
