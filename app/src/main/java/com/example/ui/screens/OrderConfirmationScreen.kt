package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OrderLineSnapshot
import com.example.data.model.OrderRecord
import com.example.ui.components.BrandLogo
import com.example.ui.components.CartHeaderButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.components.HardwareImage
import com.example.ui.components.RoboCoreFooter
import com.example.ui.components.StatusPill
import com.example.ui.components.WishlistHeaderButton
import com.example.ui.components.cyberGridBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MonoTypography
import com.example.ui.theme.RoboCoreThemeExtras
import com.example.ui.viewmodel.NewsletterState
import com.example.util.formatInr

@Composable
fun OrderConfirmationScreen(
    order: OrderRecord?,
    wishlistCount: Int,
    cartItemCount: Int,
    isMedium: Boolean,
    isExpanded: Boolean,
    newsletterState: NewsletterState,
    onContinueExploring: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenWishlistSheet: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenDatasheetDocs: () -> Unit,
    onSubscribeNewsletter: (String) -> Unit,
    onResetNewsletterError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outline = MaterialTheme.colorScheme.outline
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberGridBackground(cellSize = if (isExpanded) 48.dp else 40.dp)
    ) {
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
                    .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandLogo(onClick = onContinueExploring, isExpanded = isExpanded)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    WishlistHeaderButton(badgeCount = wishlistCount, onClick = onOpenWishlistSheet)
                    CartHeaderButton(
                        itemCount = cartItemCount,
                        onClick = onOpenCart,
                        showLabel = isExpanded
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .testTag("order_confirmation_scroll"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isExpanded) 1312.dp else 720.dp)
                    .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = if (isExpanded) 28.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (order == null) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.order_not_found),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            GlowingPrimaryButton(
                                text = stringResource(R.string.cta_continue_exploring),
                                trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                                onClick = onContinueExploring
                            )
                        }
                    }
                } else {
                    ConfirmationHeroCard(
                        order = order,
                        isExpanded = isExpanded,
                        onContinueExploring = onContinueExploring
                    )

                    ShipmentTelemetryCard(
                        order = order,
                        isMedium = isMedium,
                        isExpanded = isExpanded
                    )

                    if (isExpanded) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            OrderedHardwareCard(
                                order = order,
                                onOpenProduct = onOpenProduct,
                                modifier = Modifier.weight(0.58f)
                            )
                            DispatchGstSummaryCard(
                                order = order,
                                modifier = Modifier.weight(0.42f)
                            )
                        }
                    } else {
                        OrderedHardwareCard(order = order, onOpenProduct = onOpenProduct)
                        DispatchGstSummaryCard(order = order)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            RoboCoreFooter(
                newsletterState = newsletterState,
                onSubscribe = onSubscribeNewsletter,
                onResetError = onResetNewsletterError,
                onOpenDatasheetDocs = onOpenDatasheetDocs,
                isExpanded = isExpanded,
                applyNavigationBarsPadding = true
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfirmationHeroCard(
    order: OrderRecord,
    isExpanded: Boolean,
    onContinueExploring: () -> Unit
) {
    val success = RoboCoreThemeExtras.colors.success
    val etaText = buildAnnotatedString {
        append(stringResource(R.string.order_eta_prefix))
        withStyle(
            SpanStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium
            )
        ) {
            append(stringResource(R.string.order_eta_time))
        }
        append(stringResource(R.string.order_eta_suffix))
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth().testTag("order_confirmation_card"),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        glowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        contentPadding = PaddingValues(if (isExpanded) 24.dp else 18.dp)
    ) {
        val infoBlock: @Composable (Modifier) -> Unit = { mod ->
            Row(
                modifier = mod,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(success.copy(alpha = 0.16f))
                        .border(1.dp, success.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = success,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            text = stringResource(R.string.order_number_format, order.orderNumber),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        )
                        StatusPill(
                            text = stringResource(R.string.badge_esd_express),
                            containerColor = success.copy(alpha = 0.15f),
                            contentColor = success,
                            borderColor = success.copy(alpha = 0.35f)
                        )
                    }
                    Text(
                        text = stringResource(R.string.order_confirmed_title),
                        style = if (isExpanded) MaterialTheme.typography.displayMedium
                        else MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = etaText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                infoBlock(Modifier.weight(1f))
                GlowingPrimaryButton(
                    text = stringResource(R.string.cta_continue_exploring),
                    trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    onClick = onContinueExploring,
                    modifier = Modifier.testTag("continue_exploring_button")
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                infoBlock(Modifier.fillMaxWidth())
                GlowingPrimaryButton(
                    text = stringResource(R.string.cta_continue_exploring),
                    trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    onClick = onContinueExploring,
                    modifier = Modifier.fillMaxWidth().testTag("continue_exploring_button")
                )
            }
        }
    }
}

private data class TelemetryStage(
    val icon: ImageVector,
    val status: String,
    val title: String,
    val body: String,
    val activeStrength: Int // 2 = done/strong, 1 = in progress, 0 = pending
)

@Composable
private fun ShipmentTelemetryCard(
    order: OrderRecord,
    isMedium: Boolean,
    isExpanded: Boolean
) {
    val shortDestination = order.shippingAddress.substringBefore(",").ifBlank { order.shippingAddress }
    val stages = listOf(
        TelemetryStage(
            icon = Icons.Outlined.Verified,
            status = order.placedTimeIst,
            title = stringResource(R.string.telemetry_verified_title),
            body = stringResource(R.string.telemetry_verified_body, order.paymentMethod.telemetryLabel),
            activeStrength = 2
        ),
        TelemetryStage(
            icon = Icons.Outlined.Inventory2,
            status = stringResource(R.string.telemetry_esd_status),
            title = stringResource(R.string.telemetry_esd_title),
            body = stringResource(R.string.telemetry_esd_body),
            activeStrength = 1
        ),
        TelemetryStage(
            icon = Icons.Outlined.LocalShipping,
            status = stringResource(R.string.telemetry_transit_status),
            title = stringResource(R.string.telemetry_transit_title),
            body = stringResource(R.string.telemetry_transit_body),
            activeStrength = 0
        ),
        TelemetryStage(
            icon = Icons.Outlined.LocationOn,
            status = stringResource(R.string.telemetry_delivered_status),
            title = stringResource(R.string.telemetry_delivered_title),
            body = stringResource(R.string.telemetry_delivered_body, shortDestination),
            activeStrength = 0
        )
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(if (isExpanded) 24.dp else 18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_shipment_telemetry),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.awb_format, order.awbCode),
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            when {
                isExpanded -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        stages.forEach { stage ->
                            TelemetryStepTile(stage = stage, modifier = Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
                isMedium -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stages.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { stage ->
                                    TelemetryStepTile(stage = stage, modifier = Modifier.weight(1f).fillMaxHeight())
                                }
                            }
                        }
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stages.forEach { stage ->
                            TelemetryStepTile(stage = stage, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryStepTile(
    stage: TelemetryStage,
    modifier: Modifier = Modifier
) {
    val bg: Color
    val border: Color
    val accent: Color
    val titleColor: Color
    when (stage.activeStrength) {
        2 -> {
            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
            border = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            accent = MaterialTheme.colorScheme.primary
            titleColor = MaterialTheme.colorScheme.onSurface
        }
        1 -> {
            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f)
            border = MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)
            accent = MaterialTheme.colorScheme.primary
            titleColor = MaterialTheme.colorScheme.onSurface
        }
        else -> {
            bg = MaterialTheme.colorScheme.surfaceContainerLow
            border = MaterialTheme.colorScheme.outlineVariant
            accent = MaterialTheme.colorScheme.onSurfaceVariant
            titleColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = stage.icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stage.status,
                style = MonoTypography.small,
                color = accent
            )
        }
        Text(
            text = stage.title,
            style = MaterialTheme.typography.titleMedium,
            color = titleColor
        )
        Text(
            text = stage.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OrderedHardwareCard(
    order: OrderRecord,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.section_ordered_hardware, order.itemCount),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            order.items.forEach { item ->
                OrderedHardwareRow(item = item, onClick = { onOpenProduct(item.productId) })
            }
        }
    }
}

@Composable
private fun OrderedHardwareRow(
    item: OrderLineSnapshot,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) {
            HardwareImage(
                imageUrl = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.order_item_sku_qty, item.sku, item.quantity),
                style = MonoTypography.small,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = formatInr(item.lineTotalInr),
            style = MonoTypography.medium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun DispatchGstSummaryCard(
    order: OrderRecord,
    modifier: Modifier = Modifier
) {
    val success = RoboCoreThemeExtras.colors.success
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.section_dispatch_gst),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_shipping_to),
                    style = MonoTypography.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = order.shippingAddress,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (order.gstin.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.gstin_display_format, order.gstin),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.label_payment),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = order.paymentMethod.receiptLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                StatusPill(
                    text = stringResource(R.string.badge_paid),
                    containerColor = success.copy(alpha = 0.15f),
                    contentColor = success,
                    borderColor = success.copy(alpha = 0.35f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        text = formatInr(order.totalInr),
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
                        color = success
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_total_paid),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatInr(order.totalInr),
                        style = MonoTypography.large.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
