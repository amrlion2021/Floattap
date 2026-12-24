package com.floattap

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(48, 96, 48, 48)
        val t = TextView(this)
        t.text = "1) Allow display over apps\n2) Turn on FloatTap in Accessibility\n3) Open Accessibility and tap the floating button: first tap records, second tap saves."
        l.addView(t)
        val b1 = Button(this)
        b1.text = "Display over apps"
        b1.setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        l.addView(b1)
        val b2 = Button(this)
        b2.text = "Accessibility settings"
        b2.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        l.addView(b2)
        setContentView(l)
    }
}
