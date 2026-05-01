package com.calendarlock
import android.Manifest
import android.app.AppOpsManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.*
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var tvStatus: TextView
    private lateinit var tvPomodoro: TextView
    private lateinit var tvEvents: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val updater = object : Runnable {
        override fun run() { updateUI(); handler.postDelayed(this, 1000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvStatus = findViewById(R.id.tvStatus)
        tvPomodoro = findViewById(R.id.tvPomodoro)
        tvEvents = findViewById(R.id.tvEvents)
        findViewById<Button>(R.id.btnManageApps).setOnClickListener { startActivity(Intent(this, AppManagerActivity::class.java)) }
        checkPermissions()
        startService(Intent(this, FocusService::class.java))
    }

    override fun onResume() { super.onResume(); handler.post(updater) }
    override fun onPause() { super.onPause(); handler.removeCallbacks(updater) }

    private fun updateUI() {
        val event = CalendarHelper.getActiveEvent(this)
        tvStatus.text = if (event != null) "🔒 Locked: \${event.title}\nEnds at \${fmt.format(Date(event.end))}"
                        else "✅ No active event – phone unlocked"
        if (PomodoroManager.isRunning) {
            val p = if (PomodoroManager.isBlocking()) "🔴 FOCUS" else "🟢 BREAK"
            val r = PomodoroManager.remainingMs() / 1000
            tvPomodoro.text = "$p – \${r/60}:\${"%02d".format(r%60)} remaining"
        } else tvPomodoro.text = "Pomodoro: idle"
        val ev = CalendarHelper.getUpcomingEvents(this)
        tvEvents.text = if (ev.isEmpty()) "No upcoming events today"
                        else ev.take(3).joinToString("\n") { "• \${it.title} at \${fmt.format(Date(it.start))}" }
    }

    private fun checkPermissions() {
        if (checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALENDAR), 100)
        val ops = getSystemService(APP_OPS_SERVICE) as AppOpsManager
        if (ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName) != AppOpsManager.MODE_ALLOWED)
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        if (!isAccessibilityEnabled())
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun isAccessibilityEnabled() =
        Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)?.contains(packageName) == true
}
