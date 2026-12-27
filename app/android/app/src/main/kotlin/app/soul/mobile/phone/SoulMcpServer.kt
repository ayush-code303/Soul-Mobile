package app.soul.mobile.phone

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Token-authenticated local HTTP/JSON-RPC MCP server bound strictly to 127.0.0.1.
 * Exposes Android phone-control tools to both the in-app agent engine and embedded CLI agents
 * while routing sensitive actions through SoulSafetyRules and user approval prompts.
 */
class SoulMcpServer(
    private val context: Context,
    private val requestApproval: (id: String, summary: String, detail: String) -> Unit,
    private val onToolEvent: (tool: String, summary: String, mood: String) -> Unit,
) {
    private val executor = Executors.newCachedThreadPool()
    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private val pendingDecisions = ConcurrentHashMap<String, Pair<CountDownLatch, AtomicBoolean>>()

    val token: String = generateToken()
    @Volatile
    var port: Int = 0
        private set

    val isRunning: Boolean get() = running.get() && port > 0
    val endpointUrl: String get() = if (port > 0) "http://127.0.0.1:$port/mcp" else ""

    fun start(): Int {
        if (running.get()) return port
        val socket = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
        serverSocket = socket
        port = socket.localPort
        running.set(true)
        executor.execute {
            while (running.get()) {
                try {
                    val client = socket.accept()
                    executor.execute { handleClient(client) }
                } catch (_: Exception) {
                    if (!running.get()) break
                }
            }
        }
        return port
    }

    fun stop() {
        running.set(false)
        runCatching { serverSocket?.close() }
        serverSocket = null
        port = 0
        resolveAllPending(false)
    }

    fun resolveApproval(id: String, approved: Boolean): Boolean {
        val entry = pendingDecisions.remove(id) ?: return false
        entry.second.set(approved)
        entry.first.countDown()
        return true
    }

    fun resolveAllPending(approved: Boolean) {
        for ((id, entry) in pendingDecisions) {
            entry.second.set(approved)
            entry.first.countDown()
            pendingDecisions.remove(id)
        }
    }

    fun getToolDefinitions(): JSONArray {
        val arr = JSONArray()
        arr.put(toolDef("screen_read", "Read the current screen UI hierarchy as compact text.", emptyList()))
        arr.put(
            toolDef(
                "tap_text",
                "Tap the first UI element matching the given label or view id.",
                listOf("query" to "Visible label, content description, or view id substring"),
                required = listOf("query"),
            ),
        )
        arr.put(
            toolDef(
                "tap_xy",
                "Tap screen coordinates (x, y) in pixels.",
                listOf("x" to "X pixel coordinate", "y" to "Y pixel coordinate"),
                required = listOf("x", "y"),
                numericKeys = setOf("x", "y"),
            ),
        )
        arr.put(
            toolDef(
                "type_text",
                "Type text into the focused or first editable field (never types into password/OTP fields).",
                listOf("text" to "Text to type"),
                required = listOf("text"),
            ),
        )
        arr.put(
            toolDef(
                "scroll",
                "Scroll the current screen up or down.",
                listOf("direction" to "Either 'up' or 'down'"),
                required = listOf("direction"),
            ),
        )
        arr.put(toolDef("press_back", "Press Android Back.", emptyList()))
        arr.put(toolDef("press_home", "Return to Android Home screen.", emptyList()))
        arr.put(toolDef("press_recents", "Open Android Recent Apps.", emptyList()))
        arr.put(
            toolDef(
                "open_app",
                "Launch an installed Android app by name or package name.",
                listOf("app" to "App label or Android package name"),
                required = listOf("app"),
            ),
        )
        arr.put(toolDef("list_apps", "List launchable apps on the device.", emptyList()))
        arr.put(
            toolDef(
                "wait_ms",
                "Wait briefly for UI transitions.",
                listOf("ms" to "Milliseconds to wait (100..5000)"),
                required = listOf("ms"),
                numericKeys = setOf("ms"),
            ),
        )
        return arr
    }

    fun executeTool(name: String, args: JSONObject): Pair<String, Boolean> {
        return try {
            when (name) {
                "screen_read" -> {
                    val svc = SoulAccessibilityService.instance
                        ?: return Pair("Accessibility service is not connected. Ask the user to enable Soul in Settings.", true)
                    val snap = svc.captureSnapshot()
                        ?: return Pair("Unable to read the active window right now.", true)
                    if (SoulSafetyRules.isDeniedPackage(snap.packageName)) {
                        return Pair("BLOCKED: ${snap.packageName} is protected by Soul's safety deny list.", true)
                    }
                    onToolEvent(name, "Read screen (${snap.nodes.size} items)", "working")
                    Pair(snap.toCompactText(), false)
                }

                "tap_text" -> {
                    val query = args.optString("query").trim()
                    if (query.isEmpty()) return Pair("Missing 'query'.", true)
                    val svc = SoulAccessibilityService.instance
                        ?: return Pair("Accessibility service is not connected.", true)
                    val snap = svc.captureSnapshot()
                        ?: return Pair("Unable to read screen.", true)
                    if (SoulSafetyRules.isDeniedPackage(snap.packageName)) {
                        return Pair("BLOCKED: ${snap.packageName} is protected.", true)
                    }
                    if (SoulSafetyRules.isSystemPackage(snap.packageName)) {
                        return Pair("BLOCKED: System settings/UI pages are read-only for safety.", true)
                    }
                    val node = svc.findNodeByQuery(query)
                        ?: return Pair("No element matching \"$query\" found on screen.", true)
                    val hit = SoulSafetyRules.sensitiveWord(node.label, node.viewId)
                    if (hit != null || SoulSafetyRules.requiresEveryWriteConfirm(snap.packageName)) {
                        val reason = hit?.let { "Sensitive action ($it)" } ?: "Protected app (${snap.packageName})"
                        if (!awaitApproval("Tap \"${node.label.ifBlank { query }}\"", "$reason in ${snap.packageName}")) {
                            return Pair("BLOCKED: User denied tapping \"${node.label.ifBlank { query }}\".", true)
                        }
                    }
                    val ok = svc.tapCoordinates(node.bounds.exactCenterX(), node.bounds.exactCenterY())
                    onToolEvent(name, "Tapped \"${node.label.ifBlank { query }}\"", "working")
                    Pair(if (ok) "Tapped \"${node.label.ifBlank { query }}\"." else "Tap failed or was cancelled.", !ok)
                }

                "tap_xy" -> {
                    val x = args.optDouble("x", -1.0).toFloat()
                    val y = args.optDouble("y", -1.0).toFloat()
                    if (x < 0 || y < 0) return Pair("Invalid coordinates.", true)
                    val svc = SoulAccessibilityService.instance
                        ?: return Pair("Accessibility service is not connected.", true)
                    val snap = svc.captureSnapshot()
                    if (snap != null && (SoulSafetyRules.isDeniedPackage(snap.packageName) || SoulSafetyRules.isSystemPackage(snap.packageName))) {
                        return Pair("BLOCKED: ${snap.packageName} is protected.", true)
                    }
                    if (!awaitApproval("Tap screen (${x.toInt()}, ${y.toInt()})", "Coordinate tap in ${snap?.packageName ?: "current app"}")) {
                        return Pair("BLOCKED: User denied coordinate tap.", true)
                    }
                    val ok = svc.tapCoordinates(x, y)
                    onToolEvent(name, "Tapped (${x.toInt()}, ${y.toInt()})", "working")
                    Pair(if (ok) "Tapped (${x.toInt()}, ${y.toInt()})." else "Tap cancelled.", !ok)
                }

                "type_text" -> {
                    val text = args.optString("text")
                    if (text.isEmpty()) return Pair("Missing 'text'.", true)
                    val svc = SoulAccessibilityService.instance
                        ?: return Pair("Accessibility service is not connected.", true)
                    val snap = svc.captureSnapshot()
                    if (snap != null && (SoulSafetyRules.isDeniedPackage(snap.packageName) || SoulSafetyRules.isSystemPackage(snap.packageName))) {
                        return Pair("BLOCKED: ${snap.packageName} is protected.", true)
                    }
                    if (snap != null && SoulSafetyRules.requiresEveryWriteConfirm(snap.packageName)) {
                        if (!awaitApproval("Type text in ${snap.packageName}", "\"${text.take(80)}\"")) {
                            return Pair("BLOCKED: User denied typing into ${snap.packageName}.", true)
                        }
                    }
                    val (ok, blockedSecret) = svc.typeTextIntoFocusedOrFirstEditable(text)
                    if (blockedSecret) {
                        return Pair("BLOCKED: Refusing to type into a password/OTP/secret field. Hand back to the user.", true)
                    }
                    onToolEvent(name, "Typed ${text.length} chars", "working")
                    Pair(if (ok) "Typed text successfully." else "No editable field found.", !ok)
                }

                "scroll" -> {
                    val dir = args.optString("direction", "down")
                    val svc = SoulAccessibilityService.instance
                        ?: return Pair("Accessibility service is not connected.", true)
                    val ok = svc.scroll(dir)
                    onToolEvent(name, "Scrolled $dir", "working")
                    Pair(if (ok) "Scrolled $dir." else "Scroll cancelled.", !ok)
                }

                "press_back" -> globalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK, "Pressed Back")
                "press_home" -> globalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME, "Pressed Home")
                "press_recents" -> globalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_RECENTS, "Opened Recents")

                "open_app" -> openApp(args.optString("app").trim())
                "list_apps" -> listApps()
                "wait_ms" -> {
                    val ms = args.optLong("ms", 500L).coerceIn(100L, 5000L)
                    Thread.sleep(ms)
                    Pair("Waited ${ms}ms.", false)
                }

                else -> Pair("Unknown tool: $name", true)
            }
        } catch (e: Exception) {
            Pair("Tool error (${e.javaClass.simpleName}): ${e.message}", true)
        }
    }

    private fun globalAction(action: Int, msg: String): Pair<String, Boolean> {
        val svc = SoulAccessibilityService.instance
            ?: return Pair("Accessibility service is not connected.", true)
        val ok = svc.performGlobalAction(action)
        onToolEvent("global_action", msg, "working")
        return Pair(if (ok) "$msg." else "Action failed.", !ok)
    }

    private fun openApp(query: String): Pair<String, Boolean> {
        if (query.isEmpty()) return Pair("Missing 'app'.", true)
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        val q = query.lowercase()
        val match = resolved.firstOrNull { it.activityInfo.packageName.equals(query, ignoreCase = true) }
            ?: resolved.firstOrNull { it.loadLabel(pm).toString().lowercase().contains(q) }
            ?: return Pair("No launchable app matching \"$query\".", true)
        val pkg = match.activityInfo.packageName
        if (SoulSafetyRules.isDeniedPackage(pkg)) {
            return Pair("BLOCKED: $pkg is protected by Soul's safety deny list.", true)
        }
        val launch = pm.getLaunchIntentForPackage(pkg)
            ?: return Pair("Cannot create launch intent for $pkg.", true)
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
        val label = match.loadLabel(pm).toString()
        onToolEvent("open_app", "Opened $label", "working")
        return Pair("Opened $label ($pkg).", false)
    }

    private fun listApps(): Pair<String, Boolean> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        val lines = resolved
            .map { "${it.loadLabel(pm)} (${it.activityInfo.packageName})" }
            .distinct()
            .sorted()
            .take(80)
        onToolEvent("list_apps", "Listed ${lines.size} apps", "working")
        return Pair(lines.joinToString("\n"), false)
    }

    private fun awaitApproval(summary: String, detail: String): Boolean {
        val id = System.nanoTime().toString()
        val latch = CountDownLatch(1)
        val approved = AtomicBoolean(false)
        pendingDecisions[id] = Pair(latch, approved)
        onToolEvent("approval", summary, "needs_approval")
        requestApproval(id, summary, detail)
        try {
            latch.await(90, TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            approved.set(false)
        } finally {
            pendingDecisions.remove(id)
        }
        return approved.get()
    }

    private fun handleClient(socket: Socket) {
        socket.use { s ->
            s.soTimeout = 15_000
            val input = s.getInputStream()
            val out = s.getOutputStream()
            val requestLine = readAsciiLine(input) ?: return
            val parts = requestLine.split(' ')
            if (parts.size < 2) return
            val method = parts[0]
            val path = parts[1]

            var contentLength = 0
            var authHeader = ""
            while (true) {
                val line = readAsciiLine(input) ?: break
                if (line.isEmpty()) break
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val key = line.substring(0, idx).trim().lowercase()
                    val value = line.substring(idx + 1).trim()
                    if (key == "content-length") contentLength = value.toIntOrNull() ?: 0
                    if (key == "authorization") authHeader = value
                }
            }

            if (method == "GET" && path == "/health") {
                writeHttp(out, 200, JSONObject().put("ok", true).put("service", "soul-mcp").toString())
                return
            }

            if (authHeader != "Bearer $token") {
                writeHttp(out, 401, JSONObject().put("error", "Unauthorized").toString())
                return
            }

            if (method != "POST" || path != "/mcp") {
                writeHttp(out, 404, JSONObject().put("error", "Not found").toString())
                return
            }

            val bodyBytes = readExactBytes(input, contentLength.coerceIn(0, 1_048_576))
            val body = String(bodyBytes, Charsets.UTF_8)
            val reply = handleJsonRpc(body)
            if (reply == null) {
                writeHttp(out, 204, "")
            } else {
                writeHttp(out, 200, reply)
            }
        }
    }

    private fun readAsciiLine(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        var sawAny = false
        while (true) {
            val b = input.read()
            if (b == -1) return if (sawAny) buf.toString("UTF-8") else null
            sawAny = true
            if (b == '\n'.code) break
            if (b != '\r'.code) buf.write(b)
            if (buf.size() > 16_384) break
        }
        return buf.toString("UTF-8")
    }

    private fun readExactBytes(input: InputStream, length: Int): ByteArray {
        val out = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val n = input.read(out, offset, length - offset)
            if (n <= 0) break
            offset += n
        }
        return if (offset == length) out else out.copyOf(offset)
    }

    private fun handleJsonRpc(body: String): String? {
        val req = try {
            JSONObject(body)
        } catch (_: Exception) {
            return rpcError(JSONObject.NULL, -32700, "Parse error")
        }
        if (!req.has("id")) return null
        val id = req.get("id")
        val method = req.optString("method")
        val params = req.optJSONObject("params") ?: JSONObject()

        return when (method) {
            "initialize" -> rpcResult(
                id,
                JSONObject()
                    .put("protocolVersion", "2025-03-26")
                    .put("capabilities", JSONObject().put("tools", JSONObject()))
                    .put("serverInfo", JSONObject().put("name", "soul-mobile-mcp").put("version", "0.2.0")),
            )

            "ping" -> rpcResult(id, JSONObject())

            "tools/list" -> rpcResult(id, JSONObject().put("tools", getToolDefinitions()))

            "tools/call" -> {
                val name = params.optString("name")
                val args = params.optJSONObject("arguments") ?: JSONObject()
                val (text, isErr) = executeTool(name, args)
                val content = JSONArray().put(JSONObject().put("type", "text").put("text", text))
                rpcResult(id, JSONObject().put("content", content).put("isError", isErr))
            }

            else -> rpcError(id, -32601, "Method not found: $method")
        }
    }

    private fun rpcResult(id: Any, result: JSONObject): String =
        JSONObject().put("jsonrpc", "2.0").put("id", id).put("result", result).toString()

    private fun rpcError(id: Any, code: Int, message: String): String =
        JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", id)
            .put("error", JSONObject().put("code", code).put("message", message))
            .toString()

    private fun writeHttp(out: OutputStream, status: Int, json: String) {
        val bytes = json.toByteArray(Charsets.UTF_8)
        val reason = when (status) {
            200 -> "OK"
            204 -> "No Content"
            401 -> "Unauthorized"
            404 -> "Not Found"
            else -> "Error"
        }
        val headers = "HTTP/1.1 $status $reason\r\n" +
            "Content-Type: application/json; charset=utf-8\r\n" +
            "Content-Length: ${bytes.size}\r\n" +
            "Connection: close\r\n\r\n"
        out.write(headers.toByteArray(Charsets.UTF_8))
        out.write(bytes)
        out.flush()
    }

    private fun toolDef(
        name: String,
        description: String,
        props: List<Pair<String, String>>,
        required: List<String> = emptyList(),
        numericKeys: Set<String> = emptySet(),
    ): JSONObject {
        val propObj = JSONObject()
        for ((k, desc) in props) {
            propObj.put(
                k,
                JSONObject()
                    .put("type", if (k in numericKeys) "number" else "string")
                    .put("description", desc),
            )
        }
        val reqArr = JSONArray()
        required.forEach { reqArr.put(it) }
        return JSONObject()
            .put("name", name)
            .put("description", description)
            .put(
                "inputSchema",
                JSONObject()
                    .put("type", "object")
                    .put("properties", propObj)
                    .put("required", reqArr),
            )
    }

    private fun generateToken(): String {
        val buf = ByteArray(24)
        SecureRandom().nextBytes(buf)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf)
    }
}
