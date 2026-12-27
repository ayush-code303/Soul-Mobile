package app.soul.mobile.phone

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class SoulScreenNode(
    val index: Int,
    val text: String,
    val contentDesc: String,
    val viewId: String,
    val className: String,
    val clickable: Boolean,
    val editable: Boolean,
    val scrollable: Boolean,
    val isSecret: Boolean,
    val bounds: Rect,
) {
    val label: String
        get() = when {
            text.isNotBlank() -> text
            contentDesc.isNotBlank() -> contentDesc
            else -> ""
        }
}

data class SoulScreenSnapshot(
    val packageName: String,
    val nodes: List<SoulScreenNode>,
    val width: Int,
    val height: Int,
) {
    fun toCompactText(maxNodes: Int = 90): String {
        val sb = StringBuilder()
        sb.appendLine("package=$packageName screen=${width}x$height nodes=${nodes.size}")
        for (n in nodes.take(maxNodes)) {
            val flags = buildList {
                if (n.clickable) add("click")
                if (n.editable) add("edit")
                if (n.scrollable) add("scroll")
                if (n.isSecret) add("SECRET")
                if (SoulSafetyRules.sensitiveWord(n.label, n.viewId) != null) add("⚠SENSITIVE")
            }.joinToString(",")
            val display = if (n.isSecret) SoulSafetyRules.SECRET_MASK else n.label.replace('\n', ' ').take(90)
            val idShort = n.viewId.substringAfterLast(":id/").take(36)
            sb.append("#${n.index} [${n.bounds.centerX()},${n.bounds.centerY()}]")
            if (flags.isNotEmpty()) sb.append(" ($flags)")
            if (display.isNotBlank()) sb.append(" \"$display\"")
            if (idShort.isNotBlank()) sb.append(" id=$idShort")
            sb.appendLine()
        }
        return sb.toString().trim()
    }
}

/**
 * Soul Mobile's AccessibilityService for reading the active UI tree, performing safe
 * gestures, entering text, and stopping immediately when the screen locks or disconnects.
 */
class SoulAccessibilityService : AccessibilityService() {
    private var receiverRegistered = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                onEmergencyStop?.invoke("Screen turned off")
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        try {
            val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(screenOffReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenOffReceiver, filter)
            }
            receiverRegistered = true
        } catch (_: Exception) {
            // Keep service running even if receiver registration fails on OEM ROMs.
        }
        onConnectionChanged?.invoke(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Tree is read on demand by the MCP tool server to minimize overhead.
    }

    override fun onInterrupt() {
        // System feedback interruption does not tear down the accessibility connection.
    }

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        super.onDestroy()
    }

    private fun teardown() {
        if (instance === this) instance = null
        if (receiverRegistered) {
            runCatching { unregisterReceiver(screenOffReceiver) }
            receiverRegistered = false
        }
        onEmergencyStop?.invoke("Accessibility service stopped")
        onConnectionChanged?.invoke(false)
    }

    fun captureSnapshot(): SoulScreenSnapshot? {
        val root = rootInActiveWindow ?: return null
        val pkg = root.packageName?.toString().orEmpty()
        val dm = resources.displayMetrics
        val out = mutableListOf<SoulScreenNode>()
        var idx = 0

        fun visit(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 28 || out.size >= 160) return
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            val txt = node.text?.toString().orEmpty().trim()
            val desc = node.contentDescription?.toString().orEmpty().trim()
            val hint = if (Build.VERSION.SDK_INT >= 26) node.hintText?.toString().orEmpty().trim() else ""
            val viewId = node.viewIdResourceName.orEmpty()
            val cls = node.className?.toString().orEmpty()
            val isSecret = SoulSafetyRules.isSecretField(hint, desc.ifBlank { txt }, viewId, node.isPassword)
            val interesting = node.isVisibleToUser && (
                node.isClickable || node.isEditable || node.isScrollable ||
                    txt.isNotEmpty() || desc.isNotEmpty()
                )
            if (interesting && bounds.width() > 0 && bounds.height() > 0) {
                out.add(
                    SoulScreenNode(
                        index = idx++,
                        text = txt,
                        contentDesc = desc,
                        viewId = viewId,
                        className = cls,
                        clickable = node.isClickable,
                        editable = node.isEditable,
                        scrollable = node.isScrollable,
                        isSecret = isSecret,
                        bounds = bounds,
                    ),
                )
            }
            for (i in 0 until node.childCount) {
                visit(node.getChild(i), depth + 1)
            }
        }

        visit(root, 0)
        return SoulScreenSnapshot(
            packageName = pkg,
            nodes = out,
            width = dm.widthPixels,
            height = dm.heightPixels,
        )
    }

    fun findNodeByQuery(query: String): SoulScreenNode? {
        val snap = captureSnapshot() ?: return null
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null
        return snap.nodes.firstOrNull { it.label.lowercase() == q }
            ?: snap.nodes.firstOrNull { it.label.lowercase().contains(q) }
            ?: snap.nodes.firstOrNull { it.viewId.lowercase().contains(q) }
    }

    fun tapCoordinates(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x.coerceAtLeast(1f), y.coerceAtLeast(1f)) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 75))
            .build()
        return dispatchBlocking(gesture)
    }

    fun scroll(direction: String): Boolean {
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val (startY, endY) = when (direction.lowercase()) {
            "up" -> Pair(dm.heightPixels * 0.28f, dm.heightPixels * 0.74f)
            else -> Pair(dm.heightPixels * 0.74f, dm.heightPixels * 0.28f)
        }
        val path = Path().apply {
            moveTo(cx, startY)
            lineTo(cx, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 280))
            .build()
        return dispatchBlocking(gesture)
    }

    fun typeTextIntoFocusedOrFirstEditable(text: String): Pair<Boolean, Boolean> {
        val root = rootInActiveWindow ?: return Pair(false, false)
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        val target = focused ?: findFirstEditable(root) ?: return Pair(false, false)
        val hint = if (Build.VERSION.SDK_INT >= 26) target.hintText?.toString() else null
        val isSecret = SoulSafetyRules.isSecretField(
            hint,
            target.contentDescription?.toString(),
            target.viewIdResourceName,
            target.isPassword,
        )
        if (isSecret) return Pair(false, true)
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        val ok = target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        return Pair(ok, false)
    }

    private fun findFirstEditable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable && node.isVisibleToUser) return node
        for (i in 0 until node.childCount) {
            findFirstEditable(node.getChild(i))?.let { return it }
        }
        return null
    }

    private fun dispatchBlocking(gesture: GestureDescription): Boolean {
        val latch = CountDownLatch(1)
        val ok = AtomicBoolean(false)
        val accepted = dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    ok.set(true)
                    latch.countDown()
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    ok.set(false)
                    latch.countDown()
                }
            },
            null,
        )
        if (!accepted) return false
        latch.await(2500, TimeUnit.MILLISECONDS)
        return ok.get()
    }

    companion object {
        @Volatile
        var instance: SoulAccessibilityService? = null
            private set

        @Volatile
        var onConnectionChanged: ((Boolean) -> Unit)? = null

        @Volatile
        var onEmergencyStop: ((String) -> Unit)? = null

        fun isConnected(): Boolean = instance != null

        fun component(context: Context) = ComponentName(context.packageName, SoulAccessibilityService::class.java.name)

        fun isEnabled(context: Context): Boolean {
            val list = try {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            } catch (_: Exception) {
                null
            } ?: return false
            val me = component(context)
            return list.split(':').any { ComponentName.unflattenFromString(it.trim()) == me }
        }
    }
}
