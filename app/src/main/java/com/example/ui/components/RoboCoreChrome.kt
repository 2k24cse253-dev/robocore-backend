package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.MonoTypography
import com.example.ui.theme.RoboCoreThemeExtras
import com.example.ui.viewmodel.NewsletterState

fun Modifier.cyberGridBackground(
    cellSize: Dp = 40.dp,
    animate: Boolean = true
): Modifier = composed {
    val bgColor = MaterialTheme.colorScheme.surface
    val lineColor = RoboCoreThemeExtras.colors.gridLine
    val offsetFraction = if (animate) {
        val transition = rememberInfiniteTransition(label = "cyber_grid_drift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cyber_grid_offset"
        )
        value
    } else {
        0f
    }

    drawBehind {
        drawRect(color = bgColor)
        val stepPx = cellSize.toPx()
        if (stepPx <= 0f) return@drawBehind
        val shift = stepPx * offsetFraction
        var x = -stepPx + shift
        while (x <= size.width + stepPx) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
            x += stepPx
        }
        var y = -stepPx + shift
        while (y <= size.height + stepPx) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
            y += stepPx
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f),
    borderColor: Color = MaterialTheme.colorScheme.outline,
    borderWidth: Dp = 1.dp,
    glowColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val highlight = RoboCoreThemeExtras.colors.glassHighlight
    val glowModifier = if (glowColor != null) {
        Modifier.drawBehind {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = maxOf(size.width, size.height) * 0.75f
                ),
                cornerRadius = CornerRadius(24.dp.toPx())
            )
        }
    } else {
        Modifier
    }

    val topHighlightModifier = Modifier.drawWithContent {
        drawContent()
        drawLine(
            color = highlight,
            start = Offset(14.dp.toPx(), 1.dp.toPx()),
            end = Offset(size.width - 14.dp.toPx(), 1.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.then(glowModifier).then(topHighlightModifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    } else {
        Surface(
            modifier = modifier.then(glowModifier).then(topHighlightModifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}

@Composable
fun GlowingPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val primary = MaterialTheme.colorScheme.primary
    val glowModifier = if (enabled) {
        Modifier.drawBehind {
            drawRoundRect(
                color = primary.copy(alpha = 0.16f),
                topLeft = Offset(-2.dp.toPx(), 1.dp.toPx()),
                size = size.copy(width = size.width + 4.dp.toPx(), height = size.height + 5.dp.toPx()),
                cornerRadius = CornerRadius(12.dp.toPx())
            )
            drawRoundRect(
                color = primary.copy(alpha = 0.22f),
                topLeft = Offset(0f, 0f),
                size = size.copy(height = size.height + 2.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
        }
    } else {
        Modifier
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(glowModifier),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = contentPadding
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun BrandLogo(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false
) {
    val logoCd = stringResource(R.string.cd_brand_logo)
    val boxSize = if (isExpanded) 36.dp else 32.dp
    val iconSize = if (isExpanded) 20.dp else 18.dp
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = logoCd }
            .padding(end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PrecisionManufacturing,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(iconSize)
            )
        }
        Text(
            text = stringResource(R.string.brand_wordmark),
            style = (if (isExpanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium)
                .copy(letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun BorderedHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    active: Boolean = false,
    badgeCount: Int = 0
) {
    val bg = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
    val border = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
    val resolvedTint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else tint
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = resolvedTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp)
                        .defaultMinSize(minWidth = 17.dp, minHeight = 17.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MonoTypography.small.copy(fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistHeaderButton(
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BorderedHeaderIconButton(
        icon = Icons.Outlined.FavoriteBorder,
        contentDescription = stringResource(R.string.cd_wishlist),
        onClick = onClick,
        badgeCount = badgeCount,
        modifier = modifier.testTag("wishlist_button")
    )
}

@Composable
fun CartHeaderButton(
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val cartCd = "${stringResource(R.string.cd_cart)}, $itemCount"
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = cartCd }
            .testTag("cart_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .padding(horizontal = if (showLabel) 14.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            if (showLabel) {
                Text(
                    text = stringResource(R.string.label_cart),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            val hasItems = itemCount > 0
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 22.dp, minHeight = 20.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasItems) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = itemCount.toString(),
                    style = MonoTypography.small.copy(fontWeight = FontWeight.Bold),
                    color = if (hasItems) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("cart_count_badge")
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = contentColor,
    shape: Shape = CircleShape
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingIconTint,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MonoTypography.small,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InStockPill(
    modifier: Modifier = Modifier,
    units: Int? = null
) {
    val success = RoboCoreThemeExtras.colors.success
    val label = if (units != null) {
        stringResource(R.string.badge_in_stock_units, units)
    } else {
        stringResource(R.string.badge_in_stock)
    }
    StatusPill(
        text = label,
        containerColor = success.copy(alpha = 0.15f),
        contentColor = success,
        borderColor = success.copy(alpha = 0.35f),
        modifier = modifier
    )
}

@Composable
fun SpecChip(
    text: String,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = textColor
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingIconTint,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MonoTypography.small,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HardwareImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    fallbackIcon: ImageVector = Icons.Outlined.DeveloperBoard
) {
    val context = LocalContext.current
    var showPlaceholder by remember(imageUrl) { mutableStateOf(true) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (showPlaceholder) {
            HardwareImagePlaceholder(icon = fallbackIcon, modifier = Modifier.fillMaxSize())
        }
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            onState = { state ->
                showPlaceholder = state !is AsyncImagePainter.State.Success
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HardwareImagePlaceholder(
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 14.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    minValue: Int = 1,
    compactVisual: Boolean = false,
    testTagPrefix: String = "qty"
) {
    val visualHeight = if (compactVisual) 36.dp else 44.dp
    val decEnabled = quantity > minValue
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDecrement,
            enabled = decEnabled,
            modifier = Modifier.testTag("${testTagPrefix}_dec")
        ) {
            Icon(
                imageVector = Icons.Outlined.Remove,
                contentDescription = stringResource(R.string.cd_decrease_qty),
                tint = if (decEnabled) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.size(if (compactVisual) 16.dp else 18.dp)
            )
        }
        Box(
            modifier = Modifier
                .height(visualHeight)
                .defaultMinSize(minWidth = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = quantity.toString(),
                style = MonoTypography.medium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("${testTagPrefix}_value")
            )
        }
        IconButton(
            onClick = onIncrement,
            modifier = Modifier.testTag("${testTagPrefix}_inc")
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_increase_qty),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(if (compactVisual) 16.dp else 18.dp)
            )
        }
    }
}

@Composable
fun ProtocolMarqueeStrip(
    isExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    val phrase = stringResource(
        if (isExpanded) R.string.marquee_protocols_expanded else R.string.marquee_protocols
    )
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = buildAnnotatedString {
        repeat(4) { index ->
            withStyle(SpanStyle(color = if (index % 2 == 0) primary else muted)) {
                append(phrase)
                append("        ")
            }
        }
    }
    val outlineColor = MaterialTheme.colorScheme.outline
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f))
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(outlineColor, Offset(0f, 0f), Offset(size.width, 0f), stroke)
                drawLine(outlineColor, Offset(0f, size.height), Offset(size.width, size.height), stroke)
            }
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = annotated,
            style = MonoTypography.medium.copy(letterSpacing = 1.8.sp),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .fillMaxWidth()
                .basicMarquee(
                    iterations = Int.MAX_VALUE,
                    repeatDelayMillis = 0,
                    initialDelayMillis = 0,
                    spacing = MarqueeSpacing(0.dp),
                    velocity = 40.dp
                )
        )
    }
}

@Composable
fun RoboCoreFooter(
    newsletterState: NewsletterState,
    onSubscribe: (String) -> Unit,
    onResetError: () -> Unit,
    onOpenDatasheetDocs: () -> Unit,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    applyNavigationBarsPadding: Boolean = true
) {
    var email by rememberSaveable { mutableStateOf("") }
    val outline = MaterialTheme.colorScheme.outline
    val navModifier = if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(outline, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
            },
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(navModifier)
                .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isExpanded) {
                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onOpenDatasheetDocs)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("footer_datasheet_link"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isExpanded) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.link_datasheet_docs),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(
                            1.dp,
                            if (newsletterState is NewsletterState.Invalid) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (email.isEmpty()) {
                        Text(
                            text = stringResource(R.string.newsletter_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            onResetError()
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onSubscribe(email) }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("newsletter_email_input")
                    )
                }

                Button(
                    onClick = { onSubscribe(email) },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                        .testTag("newsletter_submit_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(if (isExpanded) R.string.action_subscribe else R.string.action_join),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            when (newsletterState) {
                is NewsletterState.Invalid -> {
                    Text(
                        text = stringResource(R.string.newsletter_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is NewsletterState.Subscribed -> {
                    Text(
                        text = stringResource(R.string.newsletter_success, newsletterState.email),
                        style = MonoTypography.small,
                        color = RoboCoreThemeExtras.colors.success
                    )
                }
                NewsletterState.Idle -> Unit
            }
        }
    }
}
