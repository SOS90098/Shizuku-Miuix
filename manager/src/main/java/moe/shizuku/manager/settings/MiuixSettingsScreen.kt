package moe.shizuku.manager.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import moe.shizuku.manager.R
import moe.shizuku.manager.ShizukuSettings
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal data class MiuixSettingsUiState(
    val startOnBootChecked: Boolean = false,
    val startOnBootEnabled: Boolean = true,
    val startOnBootSummary: String? = null,
    val watchdogChecked: Boolean = false,
    val tcpModeVisible: Boolean = true,
    val tcpModeChecked: Boolean = true,
    val tcpModeEnabled: Boolean = true,
    val tcpModeSummary: String? = null,
    val tcpPortVisible: Boolean = true,
    val tcpPortSummary: String? = null,
    val autoDisableUsbDebuggingVisible: Boolean = false,
    val autoDisableUsbDebuggingChecked: Boolean = false,
    val autoDisableUsbDebuggingSummary: String? = null,
    val languageSummary: String? = null,
    val nightModeSummary: String? = null,
    val blackNightThemeVisible: Boolean = false,
    val blackNightThemeChecked: Boolean = false,
    val blackNightThemeSummary: String? = null,
    val systemColorVisible: Boolean = false,
    val systemColorChecked: Boolean = false,
    val updateModeSummary: String? = null,
    val translationContributorsVisible: Boolean = false,
    val translationContributorsSummary: String? = null,
    val legacyPairingVisible: Boolean = false,
    val legacyPairingChecked: Boolean = false,
    val legacyPairingSummary: String? = null,
)

/**
 * Settings are rendered with the Miuix component system. Preference changes and dialogs are
 * delegated to SettingsFragment so that existing Shizuku behavior remains the source of truth.
 */
@Composable
internal fun MiuixSettingsScreen(
    state: MiuixSettingsUiState,
    onBack: () -> Unit,
    onSwitchChange: (String, Boolean) -> Unit,
    onOpenPreference: (String) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.settings_title),
                largeTitle = stringResource(R.string.settings_title),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    TextButton(text = "‹", onClick = onBack)
                },
            )
        },
        content = { insets ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = insets.calculateTopPadding() + 8.dp,
                    end = 20.dp,
                    bottom = insets.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                item {
                    SettingsGroup(title = stringResource(R.string.settings_user_interface)) {
                        PreferenceRow(
                            title = stringResource(R.string.dark_theme),
                            summary = state.nightModeSummary,
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_NIGHT_MODE) },
                        )
                        if (state.blackNightThemeVisible) {
                            SwitchRow(
                                title = stringResource(R.string.settings_black_night_theme),
                                summary = stringResource(R.string.settings_black_night_theme_summary),
                                checked = state.blackNightThemeChecked,
                                onCheckedChange = {
                                    onSwitchChange(ShizukuSettings.Keys.KEY_BLACK_NIGHT_THEME, it)
                                },
                            )
                        }
                        if (state.systemColorVisible) {
                            SwitchRow(
                                title = stringResource(R.string.settings_use_system_color),
                                checked = state.systemColorChecked,
                                onCheckedChange = {
                                    onSwitchChange(ShizukuSettings.Keys.KEY_USE_SYSTEM_COLOR, it)
                                },
                            )
                        }
                        PreferenceRow(
                            title = stringResource(R.string.settings_language),
                            summary = state.languageSummary,
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_LANGUAGE) },
                        )
                    }
                }

                item {
                    SettingsGroup(title = stringResource(R.string.settings_behavior)) {
                        SwitchRow(
                            title = stringResource(R.string.settings_start_on_boot),
                            summary = state.startOnBootSummary,
                            checked = state.startOnBootChecked,
                            enabled = state.startOnBootEnabled,
                            onCheckedChange = {
                                onSwitchChange(ShizukuSettings.Keys.KEY_START_ON_BOOT, it)
                            },
                        )
                        SwitchRow(
                            title = stringResource(R.string.settings_watchdog),
                            summary = stringResource(R.string.settings_watchdog_summary),
                            checked = state.watchdogChecked,
                            onCheckedChange = {
                                onSwitchChange(ShizukuSettings.Keys.KEY_WATCHDOG, it)
                            },
                        )
                        if (state.tcpModeVisible) {
                            SwitchRow(
                                title = stringResource(R.string.settings_tcp_mode),
                                summary = state.tcpModeSummary,
                                checked = state.tcpModeChecked,
                                enabled = state.tcpModeEnabled,
                                onCheckedChange = {
                                    onSwitchChange(ShizukuSettings.Keys.KEY_TCP_MODE, it)
                                },
                            )
                        }
                        if (state.tcpPortVisible) {
                            PreferenceRow(
                                title = stringResource(R.string.settings_tcp_port),
                                summary = state.tcpPortSummary,
                                onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_TCP_PORT) },
                            )
                        }
                        if (state.autoDisableUsbDebuggingVisible) {
                            SwitchRow(
                                title = stringResource(R.string.settings_auto_disable_usb_debugging),
                                summary = state.autoDisableUsbDebuggingSummary,
                                checked = state.autoDisableUsbDebuggingChecked,
                                onCheckedChange = {
                                    onSwitchChange(ShizukuSettings.Keys.KEY_AUTO_DISABLE_USB_DEBUGGING, it)
                                },
                            )
                        }
                    }
                }

                if (state.legacyPairingVisible) {
                    item {
                        SettingsGroup(title = stringResource(R.string.settings_advanced)) {
                            SwitchRow(
                                title = stringResource(R.string.settings_legacy_pairing),
                                summary = stringResource(R.string.settings_legacy_pairing_summary),
                                checked = state.legacyPairingChecked,
                                onCheckedChange = {
                                    onSwitchChange(ShizukuSettings.Keys.KEY_LEGACY_PAIRING, it)
                                },
                            )
                        }
                    }
                }

                item {
                    SettingsGroup(title = stringResource(R.string.settings_support)) {
                        PreferenceRow(
                            title = stringResource(R.string.check_for_updates),
                            summary = state.updateModeSummary,
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_UPDATE_MODE) },
                        )
                        if (state.translationContributorsVisible) {
                            PreferenceInfoRow(
                                title = stringResource(R.string.settings_translation_contributors),
                                summary = state.translationContributorsSummary,
                            )
                        }
                        PreferenceRow(
                            title = stringResource(R.string.settings_help),
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_HELP) },
                        )
                        PreferenceRow(
                            title = stringResource(R.string.settings_report_bug),
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_REPORT_BUG) },
                        )
                        PreferenceRow(
                            title = stringResource(R.string.settings_translation),
                            summary = stringResource(
                                R.string.settings_translation_summary,
                                stringResource(R.string.app_name),
                            ),
                            onClick = { onOpenPreference(ShizukuSettings.Keys.KEY_TRANSLATION) },
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MiuixTheme.textStyles.subtitle,
            color = MiuixTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp),
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun PreferenceRow(
    title: String,
    summary: String? = null,
    onClick: (() -> Unit)?,
) {
    BasicComponent(
        modifier = Modifier.fillMaxWidth(),
        title = title,
        summary = summary,
        onClick = onClick,
        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
        endActions = {
            Text(
                text = "›",
                style = MiuixTheme.textStyles.title2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        },
    )
}

@Composable
private fun PreferenceInfoRow(
    title: String,
    summary: String?,
) {
    BasicComponent(
        modifier = Modifier.fillMaxWidth(),
        title = title,
        summary = summary,
        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
        enabled = false,
    )
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    BasicComponent(
        modifier = Modifier.fillMaxWidth(),
        title = title,
        summary = summary,
        onClick = { if (enabled) onCheckedChange(!checked) },
        role = Role.Switch,
        enabled = enabled,
        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
        endActions = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}
