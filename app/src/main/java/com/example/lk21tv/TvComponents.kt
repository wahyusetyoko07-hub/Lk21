package com.example.lk21tv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.TvAmberFocus
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCrimson
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvSurfaceHighlight
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

enum class TvDestination {
    HOME,
    WEBVIEW,
    SETTINGS,
    INFO,
}

@Composable
fun TvBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_tv_logo_src_1798641663160)
    } else {
        null
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
    ) {
        AsyncImage(
            model = R.drawable.ic_tv_logo_src_1798641663160,
            contentDescription = stringResource(R.string.cd_app_logo),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if (compact) 38.dp else 48.dp)
                .clip(RoundedCornerShape(10.dp)),
        )
        Column {
            Text(
                text = stringResource(R.string.brand_title),
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = TvTextPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = TvAmberFocus,
                letterSpacing = 2.sp,
            )
        }
    }
}

@Composable
fun TvActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    testTag: String = "tv_action_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "tv_btn_scale",
    )
    val bgColor = when {
        isPrimary && isFocused -> TvAmberFocus
        isPrimary -> TvCrimson
        isFocused -> TvSurfaceHighlight
        else -> TvSurfaceElevated
    }
    val contentColor = when {
        isPrimary && isFocused -> TvObsidian
        else -> TvTextPrimary
    }
    val border = if (isFocused) {
        BorderStroke(3.dp, if (isPrimary) Color.White else TvAmberFocus)
    } else {
        BorderStroke(1.dp, if (isPrimary) Color.Transparent else TvBorderSubtle)
    }

    Surface(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 52.dp)
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        contentColor = contentColor,
        border = border,
        tonalElevation = if (isFocused) 8.dp else 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = TvSurfaceElevated,
    focusedContainerColor: Color = TvSurfaceHighlight,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    testTag: String = "tv_focusable_card",
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable (isFocused: Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "tv_card_scale",
    )
    Surface(
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = shape,
        color = if (isFocused) focusedContainerColor else containerColor,
        border = BorderStroke(
            width = if (isFocused) 2.5.dp else 1.dp,
            color = if (isFocused) TvAmberFocus else TvBorderSubtle,
        ),
        tonalElevation = if (isFocused) 10.dp else 2.dp,
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content(isFocused)
        }
    }
}

@Composable
fun TvNavigationDrawerOverlay(
    visible: Boolean,
    activeDestination: TvDestination,
    canGoBack: Boolean,
    isOnline: Boolean,
    onDismiss: () -> Unit,
    onHomeClick: () -> Unit,
    onReloadClick: () -> Unit,
    onBackClick: () -> Unit,
    onWebsiteHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onInfoClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(visible) {
        if (visible) {
            runCatching { initialFocusRequester.requestFocus() }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { -it / 2 }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { -it / 2 }),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            TvObsidian.copy(alpha = 0.96f),
                            TvObsidian.copy(alpha = 0.72f),
                            Color.Transparent,
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 260.dp, max = 310.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                color = TvSurface.copy(alpha = 0.98f),
                border = BorderStroke(1.dp, TvBorderSubtle),
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TvBrandMark(compact = true)
                        TvMenuCloseChip(onClick = onDismiss)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    ConnectionStatusPill(isOnline = isOnline)
                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = TvBorderSubtle.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. Beranda
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_home),
                        icon = Icons.Filled.Home,
                        selected = activeDestination == TvDestination.HOME,
                        onClick = onHomeClick,
                        modifier = Modifier
                            .focusRequester(initialFocusRequester)
                            .testTag("menu_home"),
                    )
                    // 2. Muat Ulang
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_reload),
                        icon = Icons.Filled.Refresh,
                        selected = false,
                        onClick = onReloadClick,
                        modifier = Modifier.testTag("menu_reload"),
                    )
                    // 3. Kembali
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_back),
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        selected = false,
                        subtitle = if (canGoBack) "Riwayat tersedia" else "Tutup menu",
                        onClick = onBackClick,
                        modifier = Modifier.testTag("menu_back"),
                    )
                    // 4. Beranda Website
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_website_home),
                        icon = Icons.Filled.Language,
                        selected = activeDestination == TvDestination.WEBVIEW,
                        onClick = onWebsiteHomeClick,
                        modifier = Modifier.testTag("menu_website_home"),
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = TvBorderSubtle.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // 5. Pengaturan
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_settings),
                        icon = Icons.Filled.Settings,
                        selected = activeDestination == TvDestination.SETTINGS,
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("menu_settings"),
                    )
                    // 6. Informasi Aplikasi
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_app_info),
                        icon = Icons.Filled.Info,
                        selected = activeDestination == TvDestination.INFO,
                        onClick = onInfoClick,
                        modifier = Modifier.testTag("menu_app_info"),
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // 7. Keluar
                    TvNavMenuItem(
                        label = stringResource(R.string.menu_exit),
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        selected = false,
                        isDanger = true,
                        onClick = onExitClick,
                        modifier = Modifier.testTag("menu_exit"),
                    )
                }
            }
        }
    }
}

@Composable
private fun TvMenuCloseChip(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    Surface(
        modifier = Modifier
            .size(48.dp)
            .testTag("menu_close_button")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = CircleShape,
        color = if (isFocused) TvAmberFocus else TvSurfaceElevated,
        border = if (isFocused) BorderStroke(2.dp, Color.White) else BorderStroke(1.dp, TvBorderSubtle),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.menu_close_label),
                tint = if (isFocused) TvObsidian else TvTextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun TvNavMenuItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isDanger: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 450f),
        label = "nav_item_scale",
    )

    val containerColor = when {
        isFocused && isDanger -> TvCrimson
        isFocused -> TvSurfaceHighlight
        selected -> TvCrimson.copy(alpha = 0.22f)
        else -> Color.Transparent
    }
    val borderColor = when {
        isFocused -> TvAmberFocus
        selected -> TvCrimson.copy(alpha = 0.7f)
        else -> Color.Transparent
    }
    val contentTint = when {
        isFocused -> TvTextPrimary
        isDanger -> Color(0xFFFF6B73)
        selected -> TvAmberFocus
        else -> TvTextSecondary
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .scale(scale)
            .heightIn(min = 50.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(if (isFocused) 2.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFocused || selected) TvTextPrimary else contentTint,
                    fontWeight = if (isFocused || selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = TvTextMuted,
                        maxLines = 1,
                    )
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TvAmberFocus)
                )
            }
        }
    }
}

@Composable
fun ConnectionStatusPill(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
) {
    val dotColor = if (isOnline) Color(0xFF22C55E) else Color(0xFFEF4444)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = dotColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = if (isOnline) {
                    stringResource(R.string.status_online)
                } else {
                    stringResource(R.string.status_offline)
                },
                style = MaterialTheme.typography.labelMedium,
                color = TvTextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TvOsdBanner(
    message: String?,
    icon: ImageVector?,
    volumePercent: Int?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TvSurface.copy(alpha = 0.94f),
            border = BorderStroke(2.dp, TvAmberFocus.copy(alpha = 0.85f)),
            tonalElevation = 12.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TvAmberFocus,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column {
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = TvTextPrimary,
                    )
                    if (volumePercent != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TvSurfaceHighlight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((volumePercent.coerceIn(0, 100)) / 100f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(TvAmberFocus)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvConfirmDialog(
    title: String,
    description: String,
    confirmText: String,
    cancelText: String,
    confirmIcon: ImageVector,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmTestTag: String,
    cancelTestTag: String,
) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { cancelFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian.copy(alpha = 0.82f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 340.dp, max = 500.dp)
                .padding(24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = RoundedCornerShape(24.dp),
            color = TvSurface,
            border = BorderStroke(1.5.dp, TvBorderSubtle),
        ) {
            Column(modifier = Modifier.padding(28.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TvTextPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TvTextSecondary,
                )
                Spacer(modifier = Modifier.height(26.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                ) {
                    TvActionButton(
                        text = cancelText,
                        icon = Icons.Filled.Close,
                        onClick = onDismiss,
                        isPrimary = false,
                        testTag = cancelTestTag,
                        modifier = Modifier.focusRequester(cancelFocus),
                    )
                    TvActionButton(
                        text = confirmText,
                        icon = confirmIcon,
                        onClick = onConfirm,
                        isPrimary = true,
                        testTag = confirmTestTag,
                    )
                }
            }
        }
    }
}
