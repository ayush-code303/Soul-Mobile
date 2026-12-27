package app.soul.mobile.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import app.soul.mobile.MainActivity
import app.soul.mobile.R
import kotlin.math.abs

/**
 * Draggable floating Soul bubble overlay using the custom translucent glass Soul orb PNG.
 * Snaps cleanly to the nearest screen edge, opens Soul on tap, hides on long-press,
 * and pulses its halo color to mirror live agent mood.
 */
class SoulFloatingBubbleService : Service() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var rootView: FrameLayout? = null
    private var haloDrawable: GradientDrawable? = null
    private var params: WindowManager.LayoutParams? = null
    private var pulseAnimator: ValueAnimator? = null
    private var snapAnimator: ValueAnimator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.getStringExtra(EXTRA_MOOD)?.let { updateMood(it) }
        if (!Settings.canDrawOverlays(this)) {
            running = false
            stopSelf()
            return START_NOT_STICKY
        }
        if (rootView == null) {
            attachBubble()
        }
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachBubble() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm
        val sizePx = dp(64)
        val padPx = dp(5)

        val halo = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.TRANSPARENT)
            setStroke(dp(3), moodColor(currentMood))
        }
        haloDrawable = halo

        val container = FrameLayout(this).apply {
            background = halo
            elevation = dp(10).toFloat()
        }

        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_soul_bubble)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        val iconLp = FrameLayout.LayoutParams(sizePx - padPx * 2, sizePx - padPx * 2, Gravity.CENTER)
        container.addView(icon, iconLp)

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val dm = resources.displayMetrics
        val lp = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dm.widthPixels - sizePx - dp(12)
            y = (dm.heightPixels * 0.62f).toInt()
        }
        params = lp

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        var downTime = 0L

        container.setOnTouchListener { v: View, event: MotionEvent ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    snapAnimator?.cancel()
                    startX = lp.x
                    startY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    downTime = System.currentTimeMillis()
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                    val maxX = (resources.displayMetrics.widthPixels - lp.width).coerceAtLeast(0)
                    val maxY = (resources.displayMetrics.heightPixels - lp.height - dp(48)).coerceAtLeast(dp(48))
                    lp.x = (startX + dx).coerceIn(0, maxX)
                    lp.y = (startY + dy).coerceIn(dp(48), maxY)
                    runCatching { wm.updateViewLayout(v, lp) }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val heldMs = System.currentTimeMillis() - downTime
                    if (!moved && heldMs > 700L) {
                        stopSelf()
                    } else if (!moved) {
                        val open = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(open)
                    } else {
                        snapToNearestEdge(v, lp)
                    }
                    true
                }

                else -> false
            }
        }

        val added = runCatching {
            wm.addView(container, lp)
            true
        }.getOrDefault(false)

        if (!added) {
            running = false
            stopSelf()
            return
        }

        rootView = container
        running = true
        activeInstance = this
        startPulse()
    }

    private fun snapToNearestEdge(view: View, lp: WindowManager.LayoutParams) {
        val screenW = resources.displayMetrics.widthPixels
        val margin = dp(10)
        val targetX = if (lp.x + lp.width / 2 < screenW / 2) {
            margin
        } else {
            (screenW - lp.width - margin).coerceAtLeast(margin)
        }
        snapAnimator?.cancel()
        snapAnimator = ValueAnimator.ofInt(lp.x, targetX).apply {
            duration = 260L
            interpolator = OvershootInterpolator(0.9f)
            addUpdateListener { anim ->
                lp.x = anim.animatedValue as Int
                runCatching { windowManager?.updateViewLayout(view, lp) }
            }
            start()
        }
    }

    private fun startPulse() {
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(0.94f, 1.03f).apply {
            duration = 1600L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener { anim ->
                val s = anim.animatedValue as Float
                rootView?.scaleX = s
                rootView?.scaleY = s
            }
            start()
        }
    }

    fun updateMood(mood: String) {
        currentMood = mood
        mainHandler.post {
            haloDrawable?.setStroke(dp(3), moodColor(mood))
        }
    }

    private fun moodColor(mood: String): Int = when (mood) {
        "thinking" -> Color.parseColor("#38BDF8")
        "working", "typing" -> Color.parseColor("#7C6CF6")
        "needs_approval", "notification" -> Color.parseColor("#FBBF24")
        "happy" -> Color.parseColor("#34D399")
        "error" -> Color.parseColor("#F87171")
        "sleeping" -> Color.parseColor("#64748B")
        else -> Color.parseColor("#8B5CF6")
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    override fun onDestroy() {
        snapAnimator?.cancel()
        snapAnimator = null
        pulseAnimator?.cancel()
        pulseAnimator = null
        rootView?.let { runCatching { windowManager?.removeView(it) } }
        rootView = null
        running = false
        if (activeInstance === this) activeInstance = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_MOOD = "mood"

        @Volatile
        var running: Boolean = false
            private set

        @Volatile
        var currentMood: String = "idle"
            private set

        @Volatile
        private var activeInstance: SoulFloatingBubbleService? = null

        fun start(context: Context, mood: String = currentMood) {
            val intent = Intent(context, SoulFloatingBubbleService::class.java).putExtra(EXTRA_MOOD, mood)
            context.startService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SoulFloatingBubbleService::class.java))
        }

        fun setMood(mood: String) {
            currentMood = mood
            activeInstance?.updateMood(mood)
        }
    }
}
