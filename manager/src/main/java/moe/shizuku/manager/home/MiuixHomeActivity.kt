package moe.shizuku.manager.home

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.setContent
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import moe.shizuku.manager.R
import moe.shizuku.manager.adb.AdbPairingTutorialActivity
import moe.shizuku.manager.databinding.HomeAutomationBinding
import moe.shizuku.manager.management.AppsViewModel
import moe.shizuku.manager.management.ApplicationManagementActivity
import moe.shizuku.manager.model.ServiceStatus
import moe.shizuku.manager.settings.SettingsActivity
import moe.shizuku.manager.shell.ShellTutorialActivity
import moe.shizuku.manager.starter.Starter
import moe.shizuku.manager.starter.StarterActivity
import moe.shizuku.manager.stealth.StealthTutorialActivity
import moe.shizuku.manager.utils.EnvironmentUtils
import moe.shizuku.manager.utils.ShizukuStateMachine
import moe.shizuku.manager.utils.CustomTabsHelper
import moe.shizuku.manager.Helps
import rikka.core.util.ClipboardUtils
import rikka.html.text.HtmlCompat
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

open class MiuixHomeActivity : HomeActivity() {

    private val homeModel: HomeViewModel by viewModels()
    private val appsModel: AppsViewModel by viewModels()

    private var currentStatus by mutableStateOf(ServiceStatus())
    private var currentGrantedCount by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentStatus = homeModel.serviceStatus.value?.data ?: ServiceStatus()
        currentGrantedCount = appsModel.grantedCount.value?.data ?: 0

        homeModel.serviceStatus.observe(this) {
            currentStatus = it.data ?: ServiceStatus()
        }
        appsModel.grantedCount.observe(this) {
            currentGrantedCount = it.data ?: 0
        }

        // The legacy AppBar/RecyclerView host is retained for its existing lifecycle and
        // ViewModel wiring, but the visible home surface is now rendered by Miuix Compose.
        supportActionBar?.hide()
        findViewById<View>(R.id.toolbar_container)?.visibility = View.GONE
        findViewById<View>(android.R.id.list)?.visibility = View.GONE

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val themeController = androidx.compose.runtime.remember {
                    ThemeController(ColorSchemeMode.MonetSystem)
                }
                MiuixTheme(controller = themeController) {
                    MiuixHomeScreen(
                        status = currentStatus,
                        grantedCount = currentGrantedCount,
                        isRooted = EnvironmentUtils.isRooted(),
                        showWirelessAdb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ||
                            EnvironmentUtils.isTelevision() || EnvironmentUtils.getAdbTcpPort() > 0,
                        showPairing = EnvironmentUtils.isTlsSupported(),
                        onSettings = {
                            startActivity(Intent(this@MiuixHomeActivity, SettingsActivity::class.java))
                        },
                        onAbout = { showMiuixAbout() },
                        onStop = { showStopDialog() },
                        onWirelessGuide = {
                            CustomTabsHelper.launchUrlOrCopy(
                                this@MiuixHomeActivity,
                                Helps.ADB_ANDROID11.get()
                            )
                        },
                        onPair = {
                            startActivity(Intent(this@MiuixHomeActivity, AdbPairingTutorialActivity::class.java))
                        },
                        onStartWireless = {
                            StartWirelessAdbViewHolder.start(this@MiuixHomeActivity, lifecycleScope)
                        },
                        onStartRoot = {
                            startActivity(
                                Intent(this@MiuixHomeActivity, StarterActivity::class.java).apply {
                                    putExtra(StarterActivity.EXTRA_IS_ROOT, true)
                                }
                            )
                        },
                        onShowAdbCommand = { showAdbCommandDialog() },
                        onManageApps = {
                            startActivity(
                                Intent(this@MiuixHomeActivity, ApplicationManagementActivity::class.java)
                            )
                        },
                        onOpenTerminal = {
                            startActivity(Intent(this@MiuixHomeActivity, ShellTutorialActivity::class.java))
                        },
                        onAutomation = { showAutomationSheet() },
                        onStealth = {
                            startActivity(Intent(this@MiuixHomeActivity, StealthTutorialActivity::class.java))
                        }
                    )
                }
            }
        }

        rootView.addView(
            composeView,
            0,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun showStopDialog() {
        if (!ShizukuStateMachine.isRunning()) return
        MaterialAlertDialogBuilder(this)
            .setMessage(R.string.dialog_stop_message)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                ShizukuStateMachine.set(ShizukuStateMachine.State.STOPPING)
                runCatching { rikka.shizuku.Shizuku.exit() }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showAdbCommandDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.home_adb_button_view_command)
            .setMessage(
                HtmlCompat.fromHtml(
                    getString(R.string.home_adb_dialog_view_command_message, Starter.adbCommand)
                )
            )
            .setPositiveButton(R.string.home_adb_dialog_view_command_copy_button) { _, _ ->
                ClipboardUtils.put(this, Starter.adbCommand)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(R.string.home_adb_dialog_view_command_button_send) { _, _ ->
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, Starter.adbCommand)
                }
                startActivity(
                    Intent.createChooser(
                        send,
                        getString(R.string.home_adb_dialog_view_command_button_send)
                    )
                )
            }
            .show()
    }

    private fun showAutomationSheet() {
        val parent = FrameLayout(this)
        val binding = HomeAutomationBinding.inflate(layoutInflater, parent, false)
        AutomationViewHolder(binding, parent)
        binding.button1.performClick()
    }

    private fun showMiuixAbout() {
        val version = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "unknown"
        MaterialAlertDialogBuilder(this)
            .setTitle("Shizuku Miuix")
            .setMessage("Shizuku $version\nMiuix UI 0.8.0-rc05")
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
