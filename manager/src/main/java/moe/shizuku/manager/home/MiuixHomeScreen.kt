package moe.shizuku.manager.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import moe.shizuku.manager.model.ServiceStatus
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MiuixHomeScreen(
    status: ServiceStatus,
    grantedCount: Int,
    isRooted: Boolean,
    showWirelessAdb: Boolean,
    showPairing: Boolean,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onStop: () -> Unit,
    onWirelessGuide: () -> Unit,
    onPair: () -> Unit,
    onStartWireless: () -> Unit,
    onStartRoot: () -> Unit,
    onShowAdbCommand: () -> Unit,
    onManageApps: () -> Unit,
    onOpenTerminal: () -> Unit,
    onAutomation: () -> Unit,
    onStealth: () -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Shizuku",
                largeTitle = "Shizuku",
                scrollBehavior = scrollBehavior,
                actions = {
                    TextButton(text = "设置", onClick = onSettings)
                    TextButton(text = "关于", onClick = onAbout)
                    if (status.isRunning) {
                        TextButton(text = "停止", onClick = onStop)
                    }
                }
            )
        },
        content = { insets ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = insets.calculateTopPadding() + 8.dp,
                    end = 16.dp,
                    bottom = insets.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    StatusCard(status = status)
                }

                if (showWirelessAdb) {
                    item {
                        HomeActionCard(
                            title = "通过无线调试启动",
                            description = "Android 11 或更高版本可以直接在设备上通过无线调试启动 Shizuku，无需连接电脑。",
                            primaryLabel = "启动",
                            onPrimary = onStartWireless,
                            secondaryLabels = if (showPairing) listOf("分步指南", "配对") else listOf("分步指南"),
                            secondaryActions = if (showPairing) listOf(onWirelessGuide, onPair) else listOf(onWirelessGuide)
                        )
                    }
                }

                if (isRooted) {
                    item {
                        HomeActionCard(
                            title = "通过 Root 启动",
                            description = "使用设备上的 Root 权限启动 Shizuku。服务已经通过 Root 运行时，可以再次启动以重新连接。",
                            primaryLabel = if (status.isRunning && status.uid == 0) "重新启动" else "启动",
                            onPrimary = onStartRoot
                        )
                    }
                }

                item {
                    HomeActionCard(
                        title = "通过连接电脑启动（使用 ADB）",
                        description = "没有 Root 权限的设备可以使用电脑上的 ADB 命令启动 Shizuku。每次设备重新启动后，都需要重新执行命令。",
                        primaryLabel = "查看 ADB 命令",
                        onPrimary = onShowAdbCommand
                    )
                }

                if (status.isRunning && status.permission) {
                    item {
                        HomeActionCard(
                            title = "应用授权管理",
                            description = "当前已授权 ${grantedCount} 个应用。管理应用对 Shizuku 服务的访问权限。",
                            primaryLabel = "管理授权",
                            onPrimary = onManageApps
                        )
                    }
                    item {
                        HomeActionCard(
                            title = "终端",
                            description = "查看如何通过 Shizuku 运行 shell 命令。",
                            primaryLabel = "查看终端指南",
                            onPrimary = onOpenTerminal
                        )
                    }
                }

                item {
                    HomeActionCard(
                        title = "自动化操作",
                        description = "查看 Shizuku 自动化广播参数，可用于快捷指令或自动化工具。",
                        primaryLabel = "查看参数",
                        onPrimary = onAutomation
                    )
                }

                item {
                    HomeActionCard(
                        title = "隐身模式",
                        description = "了解 Shizuku 隐身模式的使用方式和注意事项。",
                        primaryLabel = "查看指南",
                        onPrimary = onStealth
                    )
                }

                item {
                    Text(
                        text = "Shizuku · Miuix UI 0.9.5-rc06 测试版",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 8.dp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        style = MiuixTheme.textStyles.footnote1
                    )
                }
            }
        }
    )
}

@Composable
private fun StatusCard(status: ServiceStatus) {
    val running = status.isRunning
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (running) "Shizuku 正在运行" else "Shizuku 未运行",
                    style = MiuixTheme.textStyles.title2,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = if (running) "运行中" else "未启动",
                    style = MiuixTheme.textStyles.subtitle,
                    color = if (running) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.error
                )
            }
            Text(
                text = if (running) {
                    val mode = if (status.uid == 0) "Root" else "ADB"
                    "启动方式：$mode  ·  API ${status.apiVersion}  ·  Patch ${status.patchVersion}"
                } else {
                    "选择下方一种方式启动服务。启动后，已授权的应用即可通过 Shizuku 调用系统 API。"
                },
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                style = MiuixTheme.textStyles.body1
            )
            if (running && !status.permission) {
                Text(
                    text = "服务已启动，但当前管理器尚未取得完整权限。",
                    color = MiuixTheme.colorScheme.error,
                    style = MiuixTheme.textStyles.body2
                )
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    description: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabels: List<String> = emptyList(),
    secondaryActions: List<() -> Unit> = emptyList(),
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.title3,
                color = MiuixTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            if (secondaryLabels.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    secondaryLabels.forEachIndexed { index, label ->
                        TextButton(
                            text = label,
                            onClick = secondaryActions.getOrNull(index) ?: {}
                        )
                    }
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onPrimary,
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                Text(primaryLabel)
            }
        }
    }
}
