package com.floattap

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import android.widget.Toast

class TapService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private var button: TextView? = null
    private var recorder: TextView? = null
    private var path: Path? = null
    private var dur = 100L

    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val b = TextView(this)
        b.text = "GO"
        b.setTextColor(Color.WHITE)
        b.gravity = Gravity.CENTER
        val bg = GradientDrawable()
        bg.shape = GradientDrawable.OVAL
        bg.setColor(Color.argb(170, 30, 100, 220))
        b.background = bg
        b.setOnClickListener { play() }
        b.setOnLongClickListener { record(); true }
        val lp = WindowManager.LayoutParams(
            160, 160,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.END
        lp.x = 30
        lp.y = 300
        wm.addView(b, lp)
        button = b
    }

    private fun record() {
        val r = TextView(this)
        r.text = "Do your swipe now"
        r.setTextColor(Color.WHITE)
        r.gravity = Gravity.CENTER
        r.setBackgroundColor(Color.argb(120, 0, 0, 0))
        var p = Path()
        var t0 = 0L
        r.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    p = Path()
                    p.moveTo(e.rawX, e.rawY)
                    t0 = e.eventTime
                }
                MotionEvent.ACTION_MOVE -> p.lineTo(e.rawX, e.rawY)
                MotionEvent.ACTION_UP -> {
                    p.lineTo(e.rawX, e.rawY)
                    path = p
                    dur = maxOf(50L, e.eventTime - t0)
                    wm.removeView(r)
                    recorder = null
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(r, lp)
        recorder = r
    }

    private fun play() {
        val p = path
        if (p == null) {
            Toast.makeText(this, "Long press the button to record", Toast.LENGTH_SHORT).show()
            return
        }
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, dur))
            .build()
        dispatchGesture(g, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() {
        button?.let { wm.removeView(it) }
        recorder?.let { wm.removeView(it) }
        super.onDestroy()
    }
}
