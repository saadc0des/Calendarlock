package com.calendarlock
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AppManagerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32,32,32,32) }
        root.addView(TextView(this).apply { text = "Allowed Apps"; textSize = 18f })
        val allowed = PrefsHelper.getAllowedApps(this)
        val apps = packageManager.getInstalledApplications(0)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .sortedBy { packageManager.getApplicationLabel(it).toString() }
        val inner = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (app in apps) {
            inner.addView(CheckBox(this).apply {
                text = packageManager.getApplicationLabel(app).toString()
                isChecked = app.packageName in allowed
                setOnCheckedChangeListener { _, chk ->
                    val cur = PrefsHelper.getAllowedApps(this@AppManagerActivity)
                    if (chk) cur.add(app.packageName) else cur.remove(app.packageName)
                    PrefsHelper.setAllowedApps(this@AppManagerActivity, cur)
                }
            })
        }
        root.addView(ScrollView(this).apply { addView(inner) })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
