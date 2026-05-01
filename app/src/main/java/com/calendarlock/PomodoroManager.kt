package com.calendarlock

object PomodoroManager {
    const val FOCUS_MS = 25 * 60 * 1000L
    const val BREAK_MS = 5 * 60 * 1000L
    enum class Phase { FOCUS, BREAK }

    var phase = Phase.FOCUS; private set
    var phaseEndTime = 0L; private set
    var isRunning = false; private set

    fun start() { phase = Phase.FOCUS; phaseEndTime = System.currentTimeMillis() + FOCUS_MS; isRunning = true }
    fun stop() { isRunning = false }

    fun tick(): Phase {
        if (!isRunning) return phase
        if (System.currentTimeMillis() >= phaseEndTime) {
            phase = if (phase == Phase.FOCUS) Phase.BREAK else Phase.FOCUS
            phaseEndTime = System.currentTimeMillis() + if (phase == Phase.FOCUS) FOCUS_MS else BREAK_MS
        }
        return phase
    }

    fun remainingMs() = maxOf(0L, phaseEndTime - System.currentTimeMillis())
    fun isBlocking() = isRunning && phase == Phase.FOCUS
}
