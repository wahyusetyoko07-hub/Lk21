package com.example.lk21tv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.TvAmberFocus
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvCrimson
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSuccess
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import java.util.Locale

@Composable
fun TvHomeScreen(
    isOnline: Boolean,
    hasPreviousSession: Boolean,
    onOpenWebsiteHome: () -> Unit,
    onContinueWebsite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInfo: () -> Unit,
) {
    val primaryFocus = remember { FocusRequester() }
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_tv_hero_bg_1798641663503)
    } else {
        null
    }

    LaunchedEffect(Unit) {
        runCatching { primaryFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian),
    ) {
        AsyncImage(
            model = R.drawable.img_tv_hero_bg_1798641663503,
            contentDescription = stringResource(R.string.cd_hero_backdrop),
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Cinematic dark gradient scrim for crisp 10-foot legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to TvObsidian.copy(alpha = 0.96f),
                        0.48f to TvObsidian.copy(alpha = 0.80f),
                        1f to TvObsidian.copy(alpha = 0.30f),
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to TvObsidian.copy(alpha = 0.55f),
                        0.6f to Color.Transparent,
                        1f to TvObsidian.copy(alpha = 0.92f),
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 42.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvBrandMark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ConnectionStatusPill(isOnline = isOnline)
                    TvActionButton(
                        text = stringResource(R.string.menu_open_label),
                        icon = Icons.Filled.Menu,
                        onClick = onOpenMenu,
                        isPrimary = false,
                        testTag = "home_menu_button",
                    )
                }
            }

            // Hero copy & primary TV CTAs
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .padding(vertical = 8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TvCrimson.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, TvCrimson.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = stringResource(R.string.home_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = TvAmberFocus,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.home_headline),
                    style = MaterialTheme.typography.displayLarge,
                    color = TvTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.home_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TvTextSecondary,
                    maxLines = 3,
                )
                Spacer(modifier = Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    TvActionButton(
                        text = stringResource(R.string.action_watch_now),
                        icon = Icons.Filled.PlayArrow,
                        onClick = onOpenWebsiteHome,
                        isPrimary = true,
                        testTag = "home_open_website_button",
                        modifier = Modifier.focusRequester(primaryFocus),
                    )
                    if (hasPreviousSession) {
                        TvActionButton(
                            text = stringResource(R.string.action_continue_web),
                            icon = Icons.Filled.Refresh,
                            onClick = onContinueWebsite,
                            isPrimary = false,
                            testTag = "home_continue_button",
                        )
                    }
                }
            }

            // Bottom quick-access cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                QuickFeatureCard(
                    icon = Icons.Filled.SettingsRemote,
                    title = stringResource(R.string.quick_remote_title),
                    subtitle = stringResource(R.string.quick_remote_desc),
                    onClick = onOpenInfo,
                    testTag = "card_remote_guide",
                    modifier = Modifier.weight(1f),
                )
                QuickFeatureCard(
                    icon = Icons.Filled.Settings,
                    title = stringResource(R.string.quick_settings_title),
                    subtitle = stringResource(R.string.quick_settings_desc),
                    onClick = onOpenSettings,
                    testTag = "card_settings",
                    modifier = Modifier.weight(1f),
                )
                QuickFeatureCard(
                    icon = Icons.Filled.Security,
                    title = stringResource(R.string.quick_info_title),
                    subtitle = stringResource(R.string.quick_info_desc),
                    onClick = onOpenInfo,
                    testTag = "card_info_security",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuickFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    TvFocusableSurface(
        onClick = onClick,
        modifier = modifier,
        containerColor = TvSurface.copy(alpha = 0.86f),
        testTag = testTag,
        contentPadding = PaddingValues(16.dp),
    ) { isFocused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isFocused) TvAmberFocus else TvCrimson.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isFocused) TvObsidian else TvAmberFocus,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TvTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun TvSettingsScreen(
    settings: TvSettingsState,
    webViewVersion: String,
    onBack: () -> Unit,
    onSelectQuality: (ConnectionQuality) -> Unit,
    onSelectCacheMode: (CacheMode) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onToggleAutoOpen: (Boolean) -> Unit,
    onRequestClearSession: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { firstFocus.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian)
            .padding(horizontal = 42.dp, vertical = 26.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle),
            onBack = onBack,
            backFocusRequester = firstFocus,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Left column: Connection & Cache
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_quality_title),
                    description = stringResource(R.string.settings_quality_desc),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ConnectionQuality.entries.forEach { quality ->
                            SelectableOptionPill(
                                text = quality.label,
                                selected = settings.connectionQuality == quality,
                                onClick = { onSelectQuality(quality) },
                                testTag = "quality_${quality.name.lowercase(Locale.ROOT)}",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                SettingsGroupCard(
                    title = stringResource(R.string.settings_cache_title),
                    description = stringResource(R.string.settings_cache_desc),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CacheMode.entries.forEach { mode ->
                            SelectableOptionPill(
                                text = mode.label,
                                selected = settings.cacheMode == mode,
                                onClick = { onSelectCacheMode(mode) },
                                testTag = "cache_${mode.name.lowercase(Locale.ROOT)}",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Right column: Display, Clear session, Version
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SettingsToggleCard(
                    title = stringResource(R.string.settings_fullscreen_title),
                    description = stringResource(R.string.settings_fullscreen_desc),
                    checked = settings.fullscreenEnabled,
                    onToggle = onToggleFullscreen,
                    testTag = "toggle_fullscreen",
                )
                SettingsToggleCard(
                    title = stringResource(R.string.settings_auto_open_title),
                    description = stringResource(R.string.settings_auto_open_desc),
                    checked = settings.autoOpenWebsite,
                    onToggle = onToggleAutoOpen,
                    testTag = "toggle_auto_open",
                )
                SettingsGroupCard(
                    title = stringResource(R.string.settings_clear_session_title),
                    description = stringResource(R.string.settings_clear_session_desc),
                ) {
                    TvActionButton(
                        text = stringResource(R.string.settings_clear_session_button),
                        icon = Icons.Filled.DeleteSweep,
                        onClick = onRequestClearSession,
                        isPrimary = true,
                        testTag = "clear_session_button",
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TvSurface,
                    border = BorderStroke(1.dp, TvBorderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_version_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TvTextSecondary,
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • WebView $webViewVersion",
                            style = MaterialTheme.typography.labelLarge,
                            color = TvAmberFocus,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    backFocusRequester: FocusRequester,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TvActionButton(
            text = stringResource(R.string.menu_back),
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            onClick = onBack,
            isPrimary = false,
            testTag = "screen_back_button",
            modifier = Modifier.focusRequester(backFocusRequester),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = TvTextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TvTextSecondary,
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TvSurface,
        border = BorderStroke(1.dp, TvBorderSubtle),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TvTextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TvTextSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            content()
        }
    }
}

@Composable
private fun SelectableOptionPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    TvFocusableSurface(
        onClick = onClick,
        modifier = modifier,
        containerColor = if (selected) TvCrimson.copy(alpha = 0.28f) else TvSurfaceElevated,
        focusedContainerColor = if (selected) TvCrimson else TvSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        testTag = testTag,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
    ) { isFocused ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (isFocused) Color.White else TvAmberFocus,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = TvTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    testTag: String,
) {
    TvFocusableSurface(
        onClick = { onToggle(!checked) },
        containerColor = TvSurface,
        testTag = testTag,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TvTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TvTextSecondary,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TvObsidian,
                    checkedTrackColor = TvAmberFocus,
                    uncheckedThumbColor = TvTextSecondary,
                    uncheckedTrackColor = TvSurfaceElevated,
                ),
            )
        }
    }
}

@Composable
fun TvInfoScreen(
    webViewVersion: String,
    onBack: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { firstFocus.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian)
            .padding(horizontal = 42.dp, vertical = 26.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            title = stringResource(R.string.info_title),
            subtitle = stringResource(R.string.info_subtitle),
            onBack = onBack,
            backFocusRequester = firstFocus,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TvSurface,
                    border = BorderStroke(1.dp, TvBorderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TvBrandMark()
                        InfoMetaRow("Versi", "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                        InfoMetaRow("Mesin WebView", webViewVersion)
                        InfoMetaRow("Sumber Resmi", stringResource(R.string.source_url))
                        InfoMetaRow("Orientasi", "Landscape 16:9 (HD / FHD / 4K)")
                        InfoMetaRow("Minimum Android", "Android 7.0 (API 24)")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TvSuccess.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, TvSuccess.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = TvSuccess,
                            )
                            Text(
                                text = stringResource(R.string.info_security_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TvTextPrimary,
                            )
                        }
                        Text(
                            text = stringResource(R.string.info_security_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary,
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = TvSurface,
                border = BorderStroke(1.dp, TvBorderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SettingsRemote,
                            contentDescription = null,
                            tint = TvAmberFocus,
                        )
                        Text(
                            text = stringResource(R.string.info_remote_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = TvTextPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    RemoteKeyLegendRow("D-Pad Atas / Bawah / Kiri / Kanan", "Navigasi menu dan elemen website")
                    RemoteKeyLegendRow("OK / Enter", "Pilih menu atau buka tautan")
                    RemoteKeyLegendRow("Tombol Menu", "Tampilkan / sembunyikan sidebar TV")
                    RemoteKeyLegendRow("Back", "Keluar fullscreen, mundur halaman, atau buka menu")
                    RemoteKeyLegendRow("Play / Pause", "Putar atau jeda video HTML5 aktif")
                    RemoteKeyLegendRow("Rewind / Fast Forward", "Mundur -10 dtk / Maju +10 dtk")
                    RemoteKeyLegendRow("Volume + / -", "Atur volume suara dengan indikator OSD")
                    RemoteKeyLegendRow("Home", "Simpan sesi aman & kembali ke layar utama TV")
                }
            }
        }
    }
}

@Composable
private fun InfoMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TvTextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TvTextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RemoteKeyLegendRow(keyName: String, actionDesc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TvSurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = TvAmberFocus.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, TvAmberFocus.copy(alpha = 0.5f)),
        ) {
            Text(
                text = keyName,
                style = MaterialTheme.typography.labelMedium,
                color = TvAmberFocus,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Text(
            text = actionDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = TvTextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun TvWebErrorOverlay(
    error: WebLoadError?,
    isOffline: Boolean,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    val retryFocus = remember { FocusRequester() }
    LaunchedEffect(error, isOffline) {
        runCatching { retryFocus.requestFocus() }
    }

    val title = when {
        error is WebLoadError.Ssl -> stringResource(R.string.error_ssl_title)
        isOffline -> stringResource(R.string.error_offline_title)
        else -> stringResource(R.string.error_load_title)
    }
    val description = when (error) {
        is WebLoadError.Ssl -> stringResource(R.string.error_ssl_desc)
        is WebLoadError.Http -> "Server mengembalikan kode status HTTP ${error.statusCode}. Silakan coba muat ulang."
        is WebLoadError.Network -> error.description.ifBlank { stringResource(R.string.error_offline_desc) }
        null -> stringResource(R.string.error_offline_desc)
    }
    val icon = when {
        error is WebLoadError.Ssl -> Icons.Filled.Security
        isOffline -> Icons.Filled.WifiOff
        else -> Icons.Filled.Info
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian.copy(alpha = 0.96f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            color = TvSurface,
            border = BorderStroke(1.5.dp, TvBorderSubtle),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(TvCrimson.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TvAmberFocus,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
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
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvActionButton(
                        text = stringResource(R.string.action_retry),
                        icon = Icons.Filled.Refresh,
                        onClick = onRetry,
                        isPrimary = true,
                        testTag = "error_retry_button",
                        modifier = Modifier.focusRequester(retryFocus),
                    )
                    TvActionButton(
                        text = stringResource(R.string.action_go_home),
                        icon = Icons.Filled.Home,
                        onClick = onGoHome,
                        isPrimary = false,
                        testTag = "error_home_button",
                    )
                    TvActionButton(
                        text = stringResource(R.string.action_open_menu),
                        icon = Icons.Filled.Menu,
                        onClick = onOpenMenu,
                        isPrimary = false,
                        testTag = "error_menu_button",
                    )
                }
            }
        }
    }
}

@Composable
fun TvFullscreenVideoOverlay(
    visible: Boolean,
    playback: VideoPlaybackState,
    pageTitle: String,
    onRewind: () -> Unit,
    onPlayPause: () -> Unit,
    onForward: () -> Unit,
    onExitFullscreen: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to TvObsidian.copy(alpha = 0.65f),
                        0.45f to Color.Transparent,
                        1f to TvObsidian.copy(alpha = 0.9f),
                    )
                ),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pageTitle.ifBlank { stringResource(R.string.app_name) },
                    style = MaterialTheme.typography.titleLarge,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TvActionButton(
                    text = stringResource(R.string.cd_exit_fullscreen),
                    icon = Icons.Filled.FullscreenExit,
                    onClick = onExitFullscreen,
                    isPrimary = false,
                    testTag = "fullscreen_exit_button",
                )
            }

            // Bottom remote bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val progress = if (playback.durationSec > 0.0) {
                    (playback.currentTimeSec / playback.durationSec).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = TvAmberFocus,
                    trackColor = TvSurfaceElevated,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatSeconds(playback.currentTimeSec)} / ${formatSeconds(playback.durationSec)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TvTextSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton(
                            text = "-10s",
                            icon = Icons.Filled.FastRewind,
                            onClick = onRewind,
                            testTag = "video_rewind_button",
                        )
                        TvActionButton(
                            text = if (playback.isPlaying) {
                                stringResource(R.string.video_osd_paused)
                            } else {
                                stringResource(R.string.video_osd_playing)
                            },
                            icon = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            onClick = onPlayPause,
                            isPrimary = true,
                            testTag = "video_play_pause_button",
                        )
                        TvActionButton(
                            text = "+10s",
                            icon = Icons.Filled.FastForward,
                            onClick = onForward,
                            testTag = "video_forward_button",
                        )
                    }
                }
            }
        }
    }
}

private fun formatSeconds(totalSeconds: Double): String {
    if (totalSeconds <= 0.0 || !totalSeconds.isFinite()) return "00:00"
    val secs = totalSeconds.toLong()
    val hours = secs / 3600
    val minutes = (secs % 3600) / 60
    val rem = secs % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, rem)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, rem)
    }
}
