package com.snupkindeker.timecord

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView

class TimecordAccessibilityService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var lastNode: AccessibilityNodeInfo? = null

    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { hideOverlay() }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName == packageName) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> {
                val source = event.source ?: return
                val start = source.textSelectionStart
                val end = source.textSelectionEnd

                if (start < 0 || end <= start) {
                    hideOverlay()
                    return
                }

                lastNode = source
                showOverlay(source)
            }
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> {
                // Не мешаем долгому нажатию
            }
        }
    }

    override fun onInterrupt() {
        hideOverlay()
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun showOverlay(source: AccessibilityNodeInfo) {
        handler.removeCallbacks(hideRunnable)

        val bounds = Rect()
        source.getBoundsInScreen(bounds)
        val dm = resources.displayMetrics

        // Если элемент огромный (поле ввода на весь экран), ставим кнопку внизу
        val x: Int
        val y: Int
        if (bounds.height() > dm.heightPixels / 2) {
            x = dm.widthPixels - dp(150)
            y = (bounds.top - dp(112)).coerceAtLeast(dp(88))
        } else {
            x = bounds.left.coerceIn(dp(8), dm.widthPixels - dp(140))
            y = (bounds.top - dp(56)).coerceIn(dp(80), dm.heightPixels - dp(120))
        }

        if (overlayView == null) {
            overlayView = createOverlayView()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }

        try {
            if (overlayView?.isAttachedToWindow == true) {
                windowManager.updateViewLayout(overlayView, params)
            } else {
                windowManager.addView(overlayView, params)
            }
        } catch (_: Exception) {
            overlayView = null
        }

        handler.postDelayed(hideRunnable, 5000)
    }

    private fun createOverlayView(): View {
        val tv = TextView(this).apply {
            text = getString(R.string.accessibility_overlay_button)
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#E02B2D31"))
                setStroke(dp(1), Color.parseColor("#5865F2"))
            }
            elevation = dp(6).toFloat()
            setOnClickListener { onOverlayClicked() }
        }
        return tv
    }

    private fun onOverlayClicked() {
        hideOverlay()
        val node = lastNode
        val selected = extractSelectedText(node)

        val intent = Intent(this, ProcessTextActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!selected.isNullOrBlank()) {
                putExtra(Intent.EXTRA_PROCESS_TEXT, selected)
            } else {
                // Если текст недоступен напрямую — попросим ноду скопировать его,
                // а Activity прочитает буфер обмена уже на переднем плане
                node?.performAction(AccessibilityNodeInfo.ACTION_COPY)
                putExtra("EXTRA_READ_CLIPBOARD", true)
            }
        }
        startActivity(intent)
    }

    private fun extractSelectedText(node: AccessibilityNodeInfo?): String? {
        if (node == null) return null
        val full = node.text?.toString() ?: return null
        val s = node.textSelectionStart
        val e = node.textSelectionEnd
        return if (s in 0..e && e <= full.length && e > s) {
            full.substring(s, e)
        } else {
            null
        }
    }

    private fun hideOverlay() {
        handler.removeCallbacks(hideRunnable)
        overlayView?.let {
            try {
                if (it.isAttachedToWindow) windowManager.removeView(it)
            } catch (_: Exception) {}
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}