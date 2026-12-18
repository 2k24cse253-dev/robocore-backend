package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.HardwareCatalog
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingPrimaryButton
import com.example.ui.components.HardwareImage
import com.example.ui.components.InStockPill
import com.example.ui.components.SpecChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.MonoTypography
import com.example.util.formatInr
import kotlin.math.roundToInt

fun categoryIcon(category: ProductCategory): ImageVector = when (category) {
    ProductCategory.MICROCONTROLLERS -> Icons.Outlined.DeveloperBoard
    ProductCategory.SENSORS -> Icons.Outlined.Sensors
    ProductCategory.ACTUATORS -> Icons.Outlined.Settings
    ProductCategory.POWER -> Icons.Outlined.BatteryChargingFull
}

@Composable
fun StorefrontSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboard?.hide()
                        onSearchSubmit()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_clear_search),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        IconButton(
            onClick = {
                keyboard?.hide()
                onSearchSubmit()
            },
            modifier = Modifier.testTag("submit_search_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun HeroSection(
    isExpanded: Boolean,
    onExploreClick: () -> Unit,
    onPreview3DClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isExpanded) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HeroCopy(
                    isExpanded = true,
                    onExploreClick = onExploreClick,
                    onPreview3DClick = onPreview3DClick
                )
            }
            HeroShowcaseCard(
                isExpanded = true,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusPill(
                text = stringResource(R.string.hero_badge_mobile),
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                contentColor = MaterialTheme.colorScheme.primary,
                borderColor = MaterialTheme.colorScheme.outline,
                leadingIcon = Icons.Filled.Bolt,
                leadingIconTint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = stringResource(R.string.hero_headline),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.hero_subtitle_mobile),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HeroShowcaseCard(isExpanded = false)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlowingPrimaryButton(
                    text = stringResource(R.string.cta_explore_parts),
                    onClick = onExploreClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_explore_button")
                )
                OutlinedButton(
                    onClick = onPreview3DClick,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hero_3d_preview_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cta_3d_preview),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCopy(
    isExpanded: Boolean,
    onExploreClick: () -> Unit,
    onPreview3DClick: () -> Unit
) {
    StatusPill(
        text = stringResource(R.string.hero_badge_expanded),
        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
        contentColor = MaterialTheme.colorScheme.primary,
        borderColor = MaterialTheme.colorScheme.outline,
        leadingIcon = Icons.Filled.Bolt,
        leadingIconTint = MaterialTheme.colorScheme.secondary
    )
    Text(
        text = stringResource(R.string.hero_headline),
        style = if (isExpanded) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface
    )
    Text(
        text = stringResource(R.string.hero_subtitle_expanded),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.widthIn(max = 540.dp)
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlowingPrimaryButton(
            text = stringResource(R.string.cta_explore_components),
            onClick = onExploreClick,
            trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
            modifier = Modifier.testTag("hero_explore_button")
        )
        OutlinedButton(
            onClick = onPreview3DClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("hero_3d_preview_button"),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ViewInAr,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.cta_watch_3d),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        TrustMetric(
            value = stringResource(R.string.metric_parts_value),
            label = stringResource(R.string.metric_parts_label),
            accentCyan = false,
            modifier = Modifier.weight(1f)
        )
        TrustMetric(
            value = stringResource(R.string.metric_dispatch_value),
            label = stringResource(R.string.metric_dispatch_label),
            accentCyan = true,
            modifier = Modifier.weight(1f)
        )
        TrustMetric(
            value = stringResource(R.string.metric_accuracy_value),
            label = stringResource(R.string.metric_accuracy_label),
            accentCyan = false,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TrustMetric(
    value: String,
    label: String,
    accentCyan: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MonoTypography.large.copy(fontWeight = FontWeight.Bold),
            color = if (accentCyan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroShowcaseCard(
    isExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    var inspectActive by rememberSaveable { mutableStateOf(false) }
    var orbitAngle by rememberSaveable { mutableFloatStateOf(0f) }

    val transition = rememberInfiniteTransition(label = "hero_orbital")
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_float_y"
    )
    val autoYaw by transition.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_auto_yaw"
    )
    val animatedYaw by animateFloatAsState(
        targetValue = if (inspectActive) autoYaw else orbitAngle,
        animationSpec = tween(durationMillis = 180),
        label = "hero_yaw"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (inspectActive) 1.07f else 1f,
        animationSpec = tween(durationMillis = 240),
        label = "hero_scale"
    )
    val density = LocalDensity.current.density
    val spotlightColor = MaterialTheme.colorScheme.primary
    val toggleCd = stringResource(R.string.cd_toggle_360)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(if (isExpanded) 24.dp else 16.dp),
        glowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(spotlightColor.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height * 0.48f),
                            radius = size.maxDimension * 0.6f
                        )
                    )
                },
            verticalArrangement = Arrangement.spacedBy(if (isExpanded) 14.dp else 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = stringResource(
                        if (isExpanded) R.string.hero_chip_assembly_expanded else R.string.hero_chip_assembly
                    ),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = MaterialTheme.colorScheme.outline,
                    shape = if (isExpanded) RoundedCornerShape(6.dp) else CircleShape
                )

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Switch) { inspectActive = !inspectActive }
                        .semantics { contentDescription = toggleCd }
                        .testTag("hero_360_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    StatusPill(
                        text = stringResource(
                            if (isExpanded) R.string.hero_chip_360_inspect else R.string.hero_chip_360
                        ),
                        containerColor = if (inspectActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (inspectActive) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        leadingIcon = if (isExpanded) Icons.Outlined.Autorenew else null
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isExpanded) 300.dp else 208.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            inspectActive = false
                            orbitAngle = (orbitAngle + dragAmount * 0.18f).coerceIn(-25f, 25f)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                HardwareImage(
                    imageUrl = HardwareCatalog.HERO_IMAGE_URL,
                    contentDescription = stringResource(R.string.cd_hero_image),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isExpanded) 280.dp else 200.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .graphicsLayer {
                            translationY = floatY
                            rotationY = animatedYaw
                            scaleX = animatedScale
                            scaleY = animatedScale
                            cameraDistance = 12f * density
                        }
                )

                if (isExpanded) {
                    SpecChip(
                        text = stringResource(R.string.hero_chip_clock_expanded),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                        leadingIcon = Icons.Outlined.Memory,
                        leadingIconTint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopStart).padding(top = 8.dp)
                    )
                    SpecChip(
                        text = stringResource(R.string.hero_chip_ip67),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                        leadingIcon = Icons.Outlined.Shield,
                        leadingIconTint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                    SpecChip(
                        text = stringResource(R.string.hero_chip_precision_expanded),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                        leadingIcon = Icons.Outlined.Architecture,
                        leadingIconTint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 8.dp)
                    )
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hero_orbit_angle),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = if (inspectActive) autoYaw else orbitAngle,
                        onValueChange = {
                            inspectActive = false
                            orbitAngle = it
                        },
                        valueRange = -25f..25f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.weight(1f).testTag("hero_orbit_slider")
                    )
                    Text(
                        text = "${(if (inspectActive) autoYaw else orbitAngle).roundToInt()}°",
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(38.dp)
                    )
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SpecChip(
                        text = stringResource(R.string.hero_chip_clock),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        textColor = MaterialTheme.colorScheme.onSurface
                    )
                    SpecChip(
                        text = stringResource(R.string.hero_chip_ip67),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                        textColor = MaterialTheme.colorScheme.onSurface
                    )
                    SpecChip(
                        text = stringResource(R.string.hero_chip_precision),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        textColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SubsystemBentoCard(
    category: ProductCategory,
    selected: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (category.isCrimsonAccent) MaterialTheme.colorScheme.secondary
    else MaterialTheme.colorScheme.primary
    val accentContainer = if (category.isCrimsonAccent) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.primaryContainer
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else MaterialTheme.colorScheme.outline,
        animationSpec = tween(150),
        label = "bento_border"
    )

    GlassCard(
        modifier = modifier.testTag("subsystem_${category.id}"),
        onClick = onClick,
        borderColor = borderColor,
        borderWidth = if (selected) 1.5.dp else 1.dp,
        glowColor = if (selected) accent else null,
        containerColor = if (selected) accentContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f),
        contentPadding = PaddingValues(if (isExpanded) 20.dp else 16.dp)
    ) {
        if (isExpanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentContainer)
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = category.skuCountBadge,
                        style = MonoTypography.small,
                        color = accent
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = category.labelExpanded,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = category.subtitleExpanded,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.labelMobile,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.skuCountBadge,
                    style = MonoTypography.small,
                    color = accent
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductCatalogCard(
    product: Product,
    isWishlisted: Boolean,
    isRecentlyAdded: Boolean,
    isGridCard: Boolean,
    onOpenProduct: () -> Unit,
    onQuickAdd: () -> Unit,
    onToggleWishlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickAddBg by animateColorAsState(
        targetValue = if (isRecentlyAdded) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = tween(160),
        label = "quick_add_bg"
    )
    val quickAddContent by animateColorAsState(
        targetValue = if (isRecentlyAdded) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.primary,
        animationSpec = tween(160),
        label = "quick_add_fg"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        onClick = onOpenProduct,
        contentPadding = PaddingValues(if (isGridCard) 20.dp else 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (isGridCard) 12.dp else 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InStockPill()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = product.rating.toString(),
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onToggleWishlist,
                        modifier = Modifier.testTag("wishlist_toggle_${product.id}")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_toggle_wishlist, product.titleMobile),
                            tint = if (isWishlisted) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isGridCard) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HardwareImage(
                        imageUrl = product.imageUrl,
                        contentDescription = product.titleFull,
                        fallbackIcon = categoryIcon(product.category),
                        modifier = Modifier.fillMaxWidth().height(152.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = product.titleFull,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = product.summaryMobile,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    product.chipsExpanded.forEach { chip ->
                        SpecChip(text = chip)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HardwareImage(
                            imageUrl = product.imageUrl,
                            contentDescription = product.titleMobile,
                            fallbackIcon = categoryIcon(product.category),
                            modifier = Modifier.size(68.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = product.titleMobile,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            product.chipsMobile.forEach { chip ->
                                SpecChip(text = chip)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatInr(product.priceInr),
                    style = MonoTypography.large.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onQuickAdd)
                        .testTag("quick_add_${product.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = quickAddBg,
                        border = BorderStroke(
                            1.dp,
                            if (isRecentlyAdded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(
                            text = stringResource(
                                if (isRecentlyAdded) R.string.action_added else R.string.action_quick_add
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = quickAddContent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
