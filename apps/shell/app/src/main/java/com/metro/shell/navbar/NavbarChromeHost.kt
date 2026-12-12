package com.metro.shell.navbar

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Navigation-bar half of the shared [com.metro.shell.ShellAccessibilityService].
 *
 * Hosts the Metro navigation bar as a `TYPE_ACCESSIBILITY_OVERLAY` window (see
 * [NavbarOverlayController]) and watches chrome state so the bar can hide for immersive
 * fullscreen and match the foreground app fill.
 *
 * Window-root probing ([android.view.accessibility.AccessibilityWindowInfo.getRoot]) is a
 * blocking Binder call — never run it on the main thread (see dropbox `data_app_anr` stacks).
 */
class NavbarChromeHost(private val service: AccessibilityService) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var workerThread: HandlerThread? = null
    private var workerHandler: Handler? = null
    private val probeForegroundOnNextPoll = AtomicBoolean(false)

    private val scheduleChromePoll = Runnable {
        enqueueChromePoll()
    }

    fun onConnected() {
        HandlerThread("navbar-chrome").also { thread ->
            thread.start()
            workerThread = thread
            workerHandler = Handler(thread.looper)
        }
        NavbarOverlayController.onAccessibilityServiceConnected(service)
        probeForegroundOnNextPoll.set(true)
        enqueueChromePoll()
    }

    fun onDestroy() {
        mainHandler.removeCallbacks(scheduleChromePoll)
        workerHandler?.removeCallbacksAndMessages(null)
        workerThread?.quitSafely()
        workerHandler = null
        workerThread = null
        NavbarOverlayController.onAccessibilityServiceDisconnected()
    }

    fun onAccessibilityEvent(event: AccessibilityEvent) {
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // Fast path: event already names the app — no getRoot(). Authoritative so a
                // concurrent windows probe cannot re-apply the previous package (e.g. Start).
                val pkg = event.packageName?.toString()
                if (!ForegroundAppDetector.isIgnored(pkg)) {
                    NavbarOverlayService.onForegroundPackageChanged(pkg, authoritative = true)
                }
                scheduleChromePoll(probeForeground = false)
            }
            AccessibilityEvent.TYPE_WINDOWS_CHANGED -> {
                // Immersive / multi-window — refresh nav-bar visibility; probe package off-main
                // only when needed (event often lacks a reliable package).
                scheduleChromePoll(probeForeground = true)
            }
        }
    }

    private fun scheduleChromePoll(probeForeground: Boolean) {
        if (probeForeground) {
            probeForegroundOnNextPoll.set(true)
        }
        mainHandler.removeCallbacks(scheduleChromePoll)
        mainHandler.postDelayed(scheduleChromePoll, CHROME_POLL_DEBOUNCE_MS)
    }

    private fun enqueueChromePoll() {
        val handler = workerHandler ?: return
        handler.removeCallbacksAndMessages(null)
        // Capture epoch before probing so a Start / window-state update during getRoot() wins.
        val epochAtStart = NavbarOverlayController.currentForegroundEpoch()
        handler.post {
            val probeForeground = probeForegroundOnNextPoll.getAndSet(false)
            val hidden = runCatching {
                val wm = service.getSystemService(AccessibilityService.WINDOW_SERVICE) as WindowManager
                SystemNavigationBarsDetector.areHidden(wm)
            }.getOrDefault(false)
            val pkg = if (probeForeground) {
                runCatching { ForegroundAppDetector.foregroundPackage(service.windows) }.getOrNull()
            } else {
                null
            }
            mainHandler.post {
                NavbarOverlayService.onSystemNavigationBarsHiddenChanged(hidden)
                // Inconclusive null must not clear a known foreground (keeps Start black).
                if (probeForeground && pkg != null) {
                    NavbarOverlayService.onForegroundPackageChanged(
                        pkg,
                        epoch = epochAtStart,
                        fromProbe = true,
                    )
                }
            }
        }
    }

    private companion object {
        const val CHROME_POLL_DEBOUNCE_MS = 200L
    }
}
