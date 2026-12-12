package com.metro.shell.volume

import androidx.compose.ui.graphics.Color

/** Timing and chrome tokens for the WP8.1 volume HUD. */
object VolumeHudSpec {
    const val DISMISS_MS = 2500L
    /** Delay before held rockers begin auto-stepping (matches typical key-repeat timeout). */
    const val KEY_REPEAT_INITIAL_MS = 400L
    /** Interval between auto-steps while a rocker is held. */
    const val KEY_REPEAT_INTERVAL_MS = 100L
    /**
     * Collapsed ↔ expanded height wipe. Snappy ease-out cubic so the overlay
     * feels immediate; content is a single clipped panel (no chrome swap).
     */
    const val EXPAND_COLLAPSE_MS = 200
    /**
     * Show / hide creep (top-anchored height wipe from 0 ↔ panel height).
     * Same duration as expand so entry and expand feel like one motion family.
     */
    const val SHOW_HIDE_MS = 200
    const val COLLAPSED_HEIGHT_DP = 48
    /**
     * Default (non-expanded) panel while music transport is active:
     * volume header + prev/pause/next + title/artist (WP8.1 UVC).
     */
    const val MUSIC_TRANSPORT_HEIGHT_DP = 168
    /** Dual-slider expanded panel (header/ringer + media stream + actions + chevron). */
    const val EXPANDED_HEIGHT_DP = 248
    /** Single call-slider expanded panel (header + slider). */
    const val EXPANDED_IN_CALL_HEIGHT_DP = 92
    const val BOTTOM_ROW_HEIGHT_DP = 34
    /** Row under silent/sound actions that hosts the up chevron. */
    const val CHEVRON_BELOW_ROW_HEIGHT_DP = 32
    const val CHEVRON_HEADER_SIZE_DP = 22
    const val CHEVRON_EXPANDED_SIZE_DP = 18
    /** Glyph size for silent / sound-settings action icons. */
    const val ACTION_ICON_SIZE_DP = 16
    /** Silent mode / sound settings labels — denser than stream DialogBody (16sp). */
    const val ACTION_LABEL_FONT_SP = 14
    const val HORIZONTAL_PADDING_DP = 12
    /** Circular transport control diameter in the music default HUD. */
    const val MUSIC_TRANSPORT_BUTTON_DP = 44
    /** Vertical space for the prev / play-pause / next row. */
    const val MUSIC_TRANSPORT_ROW_HEIGHT_DP = 64
    /**
     * Title + artist under the transport row.
     * Fits ListItemTitle (28sp lh) + DialogBody (22sp lh) + 2dp gap without clipping.
     */
    const val MUSIC_METADATA_HEIGHT_DP = 56

    val PanelBackground = Color(0xFF252525)
    /** Hex for [PanelBackground] — used to tint the Metro tray while the HUD is up. */
    const val PANEL_BACKGROUND_HEX = "#252525"
    val SecondaryText = Color(0xFF9E9E9E)
    val PrimaryText = Color.White

    fun panelHeightDp(
        expanded: Boolean,
        inCall: Boolean,
        musicTransport: Boolean = false,
    ): Int = when {
        expanded && inCall -> EXPANDED_IN_CALL_HEIGHT_DP
        expanded -> EXPANDED_HEIGHT_DP
        musicTransport && !inCall -> MUSIC_TRANSPORT_HEIGHT_DP
        else -> COLLAPSED_HEIGHT_DP
    }
}

enum class VolumeStreamKind {
    Ringer,
    Media,
    Call,
    ;

    val wpMax: Int
        get() = when (this) {
            Ringer, Call -> 10
            Media -> 30
        }

    val label: String
        get() = when (this) {
            Ringer -> "Ringer + Notifications"
            Media -> "Media + Apps"
            Call -> "Call volume"
        }
}

data class VolumeHudSnapshot(
    val visible: Boolean,
    val expanded: Boolean,
    val activeStream: VolumeStreamKind,
    val ringerLevel: Int,
    val mediaLevel: Int,
    val callLevel: Int,
    val silentModeOn: Boolean,
    val inCall: Boolean,
    val accentColor: androidx.compose.ui.graphics.Color,
    val mediaTransport: VolumeMediaTransport? = null,
) {
    val collapsedLevel: Int
        get() = when (activeStream) {
            VolumeStreamKind.Ringer -> ringerLevel
            VolumeStreamKind.Media -> mediaLevel
            VolumeStreamKind.Call -> callLevel
        }

    val collapsedMax: Int get() = activeStream.wpMax
    val collapsedLabel: String get() = activeStream.label

    /** Collapsed music UVC (transport + metadata) instead of the thin volume strip. */
    val showMusicTransport: Boolean
        get() = !inCall && !expanded && mediaTransport != null

    companion object {
        val Hidden = VolumeHudSnapshot(
            visible = false,
            expanded = false,
            activeStream = VolumeStreamKind.Ringer,
            ringerLevel = 0,
            mediaLevel = 0,
            callLevel = 0,
            silentModeOn = false,
            inCall = false,
            accentColor = Color(0xFF1BA1E2),
            mediaTransport = null,
        )
    }
}
