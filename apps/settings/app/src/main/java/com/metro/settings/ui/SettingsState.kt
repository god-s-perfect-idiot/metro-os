package com.metro.settings.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.metro.settings.data.ApplicationsBridge
import com.metro.settings.data.InstalledAppEntry
import com.metro.settings.data.SystemSettingsBridge
import com.metro.settings.R
import com.metro.system.MetroAccentPalette
import com.metro.system.MetroFontScale
import com.metro.system.MetroMusicLiveTileStyle
import com.metro.system.MetroPreferences
import com.metro.system.MetroStartBackground
import com.metro.system.MetroTypeface
import com.metro.system.MetroUninstallResult

enum class SettingsRoute {
    Root,
    StartTheme,
    AccentPicker,
    StartBackgroundCrop,
    IconPackPicker,
    EaseOfAccess,
    Brightness,
    StorageSense,
    About,
    AppDetail,
    ConnectedApps,
    GalleryApps,
    MusicApps,
    ConversationApps,
    GalleryAppPicker,
    GalleryAlbumPicker,
    MusicAppPicker,
    ConversationAppPicker,
    HiddenApps,
}

class SettingsState(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val prefs = MetroPreferences(appContext)
    val system = SystemSettingsBridge(appContext)
    val applications = ApplicationsBridge(appContext)

    companion object {
        /** Suite keyboard settings (`com.metro.keyboard`), not Android Settings. */
        const val KEYBOARD_PACKAGE = "com.metro.keyboard"

        /** Suite Files app (`com.metro.files`), not Android DocumentsUI / Settings. */
        const val FILES_PACKAGE = "com.metro.files"

        /**
         * Suite shell (`com.metro.shell`): status bar, navigation bar, notifications and volume
         * setup live there. Pass one of the `SHELL_PAGE_*` values as the launch extra.
         */
        const val SHELL_PACKAGE = "com.metro.shell"
        const val SHELL_EXTRA_PAGE = "com.metro.shell.extra.PAGE"
        const val SHELL_PAGE_NAVBAR = "navbar"
        const val SHELL_PAGE_STATUSBAR = "statusbar"
        const val SHELL_PAGE_VOLUME = "volume"
        const val SHELL_PAGE_NOTIFICATIONS = "notifications"

        /** Suite lock screen setup (`com.metro.lockscreen`), not Android Settings. */
        const val LOCKSCREEN_PACKAGE = "com.metro.lockscreen"

        const val PIVOT_SYSTEM = 0
        const val PIVOT_APPLICATIONS = 1
    }

    var route by mutableStateOf(SettingsRoute.Root)
        private set

    /** Root pivot: 0 = system, 1 = applications. */
    var rootPivot by mutableIntStateOf(PIVOT_SYSTEM)
        private set

    var accentHex by mutableStateOf(prefs.accentColorHex)
        private set

    var fontScale by mutableFloatStateOf(prefs.fontScale)
        private set

    var typeface by mutableStateOf(prefs.typeface)
        private set

    var showMoreColumns by mutableStateOf(prefs.showMoreColumns)
        private set

    var useCompactLayout by mutableStateOf(prefs.useCompactLayout)
        private set

    var startBackgroundEnabled by mutableStateOf(prefs.startBackgroundEnabled)
        private set

    /** Bumped on save/clear so the start+theme thumbnail reloads even when still enabled. */
    var startBackgroundEpoch by mutableIntStateOf(0)
        private set

    /** Active Android icon-pack package; null = system icons. */
    var iconPackPackage by mutableStateOf(prefs.iconPackPackage)
        private set

    /** Source photo for the Start background crop page (cleared on cancel / save). */
    var cropSourceUri by mutableStateOf<Uri?>(null)
        private set

    var brightness by mutableFloatStateOf(system.brightnessFraction())
        private set

    var applicationEntries by mutableStateOf(applications.listInstalledApps())
        private set

    var selectedApp by mutableStateOf<InstalledAppEntry?>(null)
        private set

    var appBackgroundAllowed by mutableStateOf(true)
        private set

    var appNotificationsAllowed by mutableStateOf(true)
        private set

    var showUninstallConfirm by mutableStateOf(false)
        private set

    /** One-shot Metro toast after uninstall (success or failure). */
    var uninstallToastMessage by mutableStateOf<String?>(null)
        private set

    var galleryAppPackages by mutableStateOf(prefs.galleryAppPackages)
        private set

    var galleryAlbumBucketIds by mutableStateOf(prefs.galleryAlbumBucketIds)
        private set

    var musicAppPackages by mutableStateOf(prefs.musicAppPackages)
        private set

    var musicLiveTileStyle by mutableStateOf(prefs.musicLiveTileStyle)
        private set

    var conversationAppPackages by mutableStateOf(prefs.conversationAppPackages)
        private set

    var hiddenAppPackages by mutableStateOf(prefs.hiddenAppPackages)
        private set

    val accentColor: Color
        get() = MetroPreferences.parseAccentHex(accentHex)

    val hiddenAppsSubtitle: String
        get() = when (val count = hiddenAppPackages.size) {
            0 -> appContext.getString(R.string.settings_hidden_apps_none)
            1 -> appContext.getString(R.string.settings_hidden_apps_one)
            else -> appContext.getString(R.string.settings_hidden_apps_count, count)
        }

    val accentDisplayName: String
        get() = MetroAccentPalette.displayName(accentHex)

    val fontScaleIndex: Int
        get() = MetroFontScale.indexOf(fontScale)

    fun open(route: SettingsRoute) {
        refreshSystemReads()
        this.route = route
    }

    fun selectRootPivot(index: Int) {
        rootPivot = index.coerceIn(PIVOT_SYSTEM, PIVOT_APPLICATIONS)
    }

    fun goBack() {
        when (route) {
            SettingsRoute.Root -> Unit
            SettingsRoute.StartTheme -> route = SettingsRoute.Root
            SettingsRoute.AccentPicker -> route = SettingsRoute.StartTheme
            SettingsRoute.IconPackPicker -> route = SettingsRoute.StartTheme
            SettingsRoute.StartBackgroundCrop -> {
                cropSourceUri = null
                route = SettingsRoute.StartTheme
            }
            SettingsRoute.AppDetail -> {
                showUninstallConfirm = false
                selectedApp = null
                rootPivot = PIVOT_APPLICATIONS
                refreshSystemReads()
                route = SettingsRoute.Root
            }
            SettingsRoute.ConnectedApps -> route = SettingsRoute.Root
            SettingsRoute.GalleryApps,
            SettingsRoute.MusicApps,
            SettingsRoute.ConversationApps,
            -> route = SettingsRoute.ConnectedApps
            SettingsRoute.GalleryAppPicker,
            SettingsRoute.GalleryAlbumPicker,
            -> route = SettingsRoute.GalleryApps
            SettingsRoute.MusicAppPicker -> route = SettingsRoute.MusicApps
            SettingsRoute.ConversationAppPicker -> route = SettingsRoute.ConversationApps
            SettingsRoute.HiddenApps,
            SettingsRoute.EaseOfAccess,
            SettingsRoute.Brightness,
            SettingsRoute.StorageSense,
            SettingsRoute.About,
            -> route = SettingsRoute.Root
        }
    }

    fun applyAccentHex(hex: String) {
        accentHex = MetroAccentPalette.normalizeHex(hex) ?: MetroPreferences.DEFAULT_ACCENT_HEX
        prefs.applyThemeChange(accentColorHex = accentHex)
    }

    fun applyFontScaleIndex(index: Int) {
        fontScale = MetroFontScale.fromIndex(index)
        prefs.applyThemeChange(fontScale = fontScale)
    }

    fun applyTypeface(value: MetroTypeface) {
        typeface = value
        prefs.applyThemeChange(typeface = typeface)
    }

    fun applyShowMoreColumns(enabled: Boolean) {
        showMoreColumns = enabled
        prefs.showMoreColumns = enabled
        // Compact layout only applies to the 4-column Start; clear when expanding.
        if (enabled && useCompactLayout) {
            useCompactLayout = false
            prefs.useCompactLayout = false
        }
    }

    fun applyUseCompactLayout(enabled: Boolean) {
        useCompactLayout = enabled
        prefs.useCompactLayout = enabled
    }

    fun applyIconPackPackage(packageName: String?) {
        iconPackPackage = packageName?.trim()?.takeIf { it.isNotEmpty() }
        prefs.iconPackPackage = iconPackPackage
    }

    /** Opens the crop page for a photo picked from the system picker. */
    fun beginStartBackgroundCrop(uri: Uri) {
        cropSourceUri = uri
        route = SettingsRoute.StartBackgroundCrop
    }

    fun saveStartBackground(cropped: Bitmap): Boolean {
        val ok = MetroStartBackground.save(appContext, cropped)
        if (ok) {
            startBackgroundEnabled = true
            startBackgroundEpoch++
            cropSourceUri = null
            route = SettingsRoute.StartTheme
        }
        return ok
    }

    fun clearStartBackground() {
        MetroStartBackground.clear(appContext)
        startBackgroundEnabled = false
        startBackgroundEpoch++
    }

    fun applyBrightness(fraction: Float) {
        brightness = fraction.coerceIn(0f, 1f)
        system.setBrightnessFraction(brightness)
        brightness = system.brightnessFraction()
    }

    /** Opens the metro-os keyboard settings app (WP8.1 Settings → keyboard). */
    fun openKeyboardSettings() {
        launchPackage(KEYBOARD_PACKAGE)
    }

    /** Opens the shell's navigation bar page (soft keys / overlay grants). */
    fun openNavbarSettings() {
        launchShell(SHELL_PAGE_NAVBAR)
    }

    /** Opens the shell's status bar page (system tray / overlay grants). */
    fun openStatusbarSettings() {
        launchShell(SHELL_PAGE_STATUSBAR)
    }

    /** Opens the shell's volume page (rocker HUD). */
    fun openVolumeSettings() {
        launchShell(SHELL_PAGE_VOLUME)
    }

    /** Opens the shell's notifications page (toast banners). */
    fun openNotificationsSettings() {
        launchShell(SHELL_PAGE_NOTIFICATIONS)
    }

    /** Opens the metro-os lock screen setup app (overlay + background). */
    fun openLockscreenSettings() {
        launchPackage(LOCKSCREEN_PACKAGE)
    }

    /** Opens the metro-os Files app from Storage Sense. */
    fun openFiles() {
        launchPackage(FILES_PACKAGE)
    }

    /** Opens in-Settings app detail (does not launch the target app). */
    fun openApplicationSettings(entry: InstalledAppEntry) {
        val detail = applications.loadApp(entry.packageName) ?: entry
        selectedApp = detail
        appBackgroundAllowed = applications.policy.backgroundAllowed(detail.packageName)
        appNotificationsAllowed = applications.policy.notificationsAllowed(detail.packageName)
        showUninstallConfirm = false
        route = SettingsRoute.AppDetail
    }

    fun applyAppBackgroundAllowed(allowed: Boolean) {
        val pkg = selectedApp?.packageName ?: return
        appBackgroundAllowed = allowed
        applications.policy.setBackgroundAllowed(pkg, allowed)
    }

    fun applyAppNotificationsAllowed(allowed: Boolean) {
        val pkg = selectedApp?.packageName ?: return
        appNotificationsAllowed = allowed
        applications.policy.setNotificationsAllowed(pkg, allowed)
    }

    fun openSelectedApp() {
        val pkg = selectedApp?.packageName ?: return
        applications.launchApp(pkg)
    }

    fun requestUninstallSelectedApp() {
        if (selectedApp?.canUninstall != true) return
        showUninstallConfirm = true
    }

    fun dismissUninstallConfirm() {
        showUninstallConfirm = false
    }

    fun confirmUninstallSelectedApp() {
        val app = selectedApp ?: return
        if (!app.canUninstall) return
        showUninstallConfirm = false
        val label = app.title
        applications.requestUninstall(app.packageName) { result ->
            when (result) {
                is MetroUninstallResult.Success -> {
                    uninstallToastMessage =
                        appContext.getString(R.string.settings_app_uninstall_done_toast, label)
                    selectedApp = null
                    showUninstallConfirm = false
                    rootPivot = PIVOT_APPLICATIONS
                    route = SettingsRoute.Root
                    refreshSystemReads()
                }
                is MetroUninstallResult.Failed -> {
                    uninstallToastMessage =
                        appContext.getString(R.string.settings_app_uninstall_failed_toast, label)
                }
                is MetroUninstallResult.Cancelled -> Unit
            }
        }
    }

    fun consumeUninstallToast() {
        uninstallToastMessage = null
    }

    fun applyGalleryAppPackages(packages: Set<String>) {
        galleryAppPackages = packages
        prefs.galleryAppPackages = packages
    }

    fun applyGalleryAlbumBucketIds(bucketIds: Set<String>) {
        galleryAlbumBucketIds = bucketIds
        prefs.galleryAlbumBucketIds = bucketIds
    }

    fun applyMusicAppPackages(packages: Set<String>) {
        musicAppPackages = packages
        prefs.musicAppPackages = packages
    }

    fun applyMusicLiveTileStyle(style: MetroMusicLiveTileStyle) {
        musicLiveTileStyle = style
        prefs.musicLiveTileStyle = style
    }

    fun applyConversationAppPackages(packages: Set<String>) {
        conversationAppPackages = packages
        prefs.conversationAppPackages = packages
    }

    fun applyHiddenAppPackages(packages: Set<String>) {
        hiddenAppPackages = packages
        prefs.hiddenAppPackages = packages
    }

    fun refreshSystemReads() {
        brightness = system.brightnessFraction()
        accentHex = prefs.accentColorHex
        fontScale = prefs.fontScale
        typeface = prefs.typeface
        showMoreColumns = prefs.showMoreColumns
        useCompactLayout = prefs.useCompactLayout
        startBackgroundEnabled = prefs.startBackgroundEnabled
        iconPackPackage = prefs.iconPackPackage
        galleryAppPackages = prefs.galleryAppPackages
        galleryAlbumBucketIds = prefs.galleryAlbumBucketIds
        musicAppPackages = prefs.musicAppPackages
        musicLiveTileStyle = prefs.musicLiveTileStyle
        conversationAppPackages = prefs.conversationAppPackages
        hiddenAppPackages = prefs.hiddenAppPackages
        applicationEntries = applications.listInstalledApps()
        selectedApp?.packageName?.let { pkg ->
            selectedApp = applications.loadApp(pkg)
            if (selectedApp == null && route == SettingsRoute.AppDetail) {
                showUninstallConfirm = false
                rootPivot = PIVOT_APPLICATIONS
                route = SettingsRoute.Root
            } else {
                selectedApp?.let { app ->
                    appBackgroundAllowed = applications.policy.backgroundAllowed(app.packageName)
                    appNotificationsAllowed = applications.policy.notificationsAllowed(app.packageName)
                }
            }
        }
    }

    private fun launchShell(page: String) {
        val launch = appContext.packageManager.getLaunchIntentForPackage(SHELL_PACKAGE) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launch.putExtra(SHELL_EXTRA_PAGE, page)
        appContext.startActivity(launch)
    }

    private fun launchPackage(packageName: String) {
        val launch = appContext.packageManager.getLaunchIntentForPackage(packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(launch)
    }
}
