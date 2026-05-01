package com.calendarlock
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class AppBlocker : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "android") return
        if (PrefsHelper.isFocusActive(this) && PomodoroManager.isBlocking()) {
            if (pkg !in PrefsHelper.getAllowedApps(this)) performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }
    override fun onInterrupt() {}
}
