package com.calendarlock
import android.app.*
import android.content.Intent
import android.os.*
import androidx.core.app.NotificationCompat

class FocusService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val checker = object : Runnable {
        override fun run() {
            val event = CalendarHelper.getActiveEvent(this@FocusService)
            if (event != null) {
                if (!PomodoroManager.isRunning) { PomodoroManager.start(); PrefsHelper.setFocusActive(this@FocusService, true) }
                PomodoroManager.tick()
                PrefsHelper.setFocusActive(this@FocusService, PomodoroManager.isBlocking())
            } else {
                PomodoroManager.stop()
                PrefsHelper.setFocusActive(this@FocusService, false)
            }
            updateNotification()
            handler.postDelayed(this, 30_000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(1, buildNote("CalendarLock active"))
        handler.post(checker)
    }
    override fun onDestroy() { handler.removeCallbacks(checker); super.onDestroy() }
    override fun onBind(i: Intent?) = null

    private fun updateNotification() {
        val msg = if (PomodoroManager.isRunning) {
            val p = if (PomodoroManager.isBlocking()) "🔴 Focus" else "🟢 Break"
            val r = PomodoroManager.remainingMs() / 1000
            "$p – \${r/60}m \${r%60}s left"
        } else "Monitoring calendar..."
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(1, buildNote(msg))
    }

    private fun buildNote(txt: String) = NotificationCompat.Builder(this, "focus_ch")
        .setContentTitle("CalendarLock").setContentText(txt)
        .setSmallIcon(android.R.drawable.ic_lock_lock)
        .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
        .setOngoing(true).build()

    private fun createChannel() {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(NotificationChannel("focus_ch", "Focus Status", NotificationManager.IMPORTANCE_LOW))
    }
}
