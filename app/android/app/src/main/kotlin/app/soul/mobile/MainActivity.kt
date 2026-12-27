package app.soul.mobile

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import app.soul.mobile.background.SoulBackgroundService
import app.soul.mobile.overlay.SoulFloatingBubbleService
import app.soul.mobile.phone.SoulAccessibilityService
import app.soul.mobile.phone.SoulMcpServer
import app.soul.mobile.phone.SoulRestrictedSettings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mcpServer: SoulMcpServer? = null
    private var agentChannel: MethodChannel? = null

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        val messenger = flutterEngine.dartExecutor.binaryMessenger

        val aChannel = MethodChannel(messenger, "soul/agent")
        agentChannel = aChannel

        val server = mcpServer
        server?.stop()
        val newServer = SoulMcpServer(
            context = applicationContext,
            requestApproval = { id, summary, detail ->
                mainHandler.post {
                    SoulFloatingBubbleService.setMood("needs_approval")
                    aChannel.invokeMethod(
                        "onApprovalRequest",
                        mapOf("id" to id, "summary" to summary, "detail" to detail),
                    )
                }
            },
            onToolEvent = { tool, summary, mood ->
                mainHandler.post {
                    SoulFloatingBubbleService.setMood(mood)
                    aChannel.invokeMethod(
                        "onToolEvent",
                        mapOf("tool" to tool, "summary" to summary, "mood" to mood),
                    )
                }
            },
        )
        Thread({ runCatching { newServer.start() } }, "soul-mcp-start").start()
        mcpServer = newServer

        SoulAccessibilityService.onEmergencyStop = { reason ->
            newServer.resolveAllPending(false)
            mainHandler.post {
                SoulFloatingBubbleService.setMood("idle")
                aChannel.invokeMethod("onEmergencyStop", mapOf("reason" to reason))
            }
        }

        aChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "getMcpInfo" -> result.success(
                    mapOf(
                        "running" to newServer.isRunning,
                        "endpoint" to newServer.endpointUrl,
                        "token" to newServer.token,
                    ),
                )
                "resolveApproval" -> {
                    val id = call.argument<String>("id").orEmpty()
                    val approved = call.argument<Boolean>("approved") ?: false
                    result.success(newServer.resolveApproval(id, approved))
                }
                "emergencyStop" -> {
                    newServer.resolveAllPending(false)
                    SoulFloatingBubbleService.setMood("idle")
                    result.success(true)
                }
                else -> result.notImplemented()
            }
        }

        MethodChannel(messenger, "soul/phone").setMethodCallHandler { call, result ->
            when (call.method) {
                "isAccessibilityEnabled" -> result.success(SoulAccessibilityService.isEnabled(this))
                "isAccessibilityConnected" -> result.success(SoulAccessibilityService.isConnected())
                "getRestrictedSettingsState" -> result.success(SoulRestrictedSettings.read(this) ?: "unknown")
                "openAccessibilitySettings" -> {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    result.success(null)
                }
                "openAppInfo" -> {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", packageName, null)
                    }
                    startActivity(intent)
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }

        MethodChannel(messenger, "soul/background").setMethodCallHandler { call, result ->
            when (call.method) {
                "isIgnoringBatteryOptimizations" -> {
                    val pm = getSystemService(PowerManager::class.java)
                    result.success(pm.isIgnoringBatteryOptimizations(packageName))
                }
                "isBackgroundRunning" -> result.success(SoulBackgroundService.running)
                "startBackground" -> {
                    val status = call.argument<String>("status") ?: "Soul is ready in the background"
                    SoulBackgroundService.start(this, status)
                    result.success(true)
                }
                "stopBackground" -> {
                    SoulBackgroundService.stop(this)
                    result.success(true)
                }
                "openBatteryOptimizationSettings" -> {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }

        MethodChannel(messenger, "soul/overlay").setMethodCallHandler { call, result ->
            when (call.method) {
                "canDrawOverlays" -> result.success(Settings.canDrawOverlays(this))
                "isBubbleRunning" -> result.success(SoulFloatingBubbleService.running)
                "startBubble" -> {
                    val mood = call.argument<String>("mood") ?: "idle"
                    if (Settings.canDrawOverlays(this)) {
                        SoulFloatingBubbleService.start(this, mood)
                        result.success(true)
                    } else {
                        result.success(false)
                    }
                }
                "stopBubble" -> {
                    SoulFloatingBubbleService.stop(this)
                    result.success(true)
                }
                "setMood" -> {
                    val mood = call.argument<String>("mood") ?: "idle"
                    SoulFloatingBubbleService.setMood(mood)
                    result.success(true)
                }
                "openOverlaySettings" -> {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"),
                    )
                    startActivity(intent)
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }

    override fun onDestroy() {
        SoulAccessibilityService.onEmergencyStop = null
        mcpServer?.stop()
        mcpServer = null
        super.onDestroy()
    }
}
