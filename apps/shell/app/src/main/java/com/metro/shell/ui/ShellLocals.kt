package com.metro.shell.ui

import androidx.compose.runtime.compositionLocalOf

/**
 * Bumped whenever something a page may have cached could have changed underneath it —
 * activity resume (after a trip to Android settings), Shizuku state, runtime-permission results.
 * Pages key their `remember` blocks on it.
 */
val LocalShellTick = compositionLocalOf { 0 }

/** Asks the shell root to bump [LocalShellTick]. */
val LocalShellRefresh = compositionLocalOf<() -> Unit> { {} }

/**
 * Call from every settings change. While any required permission is missing the shell shows a
 * WP toast ("permissions missing, settings may not work"); the change itself still applies.
 */
val LocalShellSettingChanged = compositionLocalOf<() -> Unit> { {} }
