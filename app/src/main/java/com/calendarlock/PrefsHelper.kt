package com.calendarlock
import android.content.Context

object PrefsHelper {
    private const val PREFS = "calendarlock_prefs"
    private const val KEY_ALLOWED = "allowed_apps"
    private const val KEY_FOCUS = "focus_active"

    fun getAllowedApps(ctx: Context): MutableSet<String> =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_ALLOWED, mutableSetOf())?.toMutableSet() ?: mutableSetOf()

    fun setAllowedApps(ctx: Context, apps: Set<String>) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_ALLOWED, apps).apply()

    fun isFocusActive(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_FOCUS, false)

    fun setFocusActive(ctx: Context, active: Boolean) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_FOCUS, active).apply()
}
