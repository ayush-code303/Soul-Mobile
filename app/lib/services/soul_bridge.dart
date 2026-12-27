import 'package:flutter/services.dart';
import '../models/soul_state.dart';

class SoulSystemStatus {
  const SoulSystemStatus({
    required this.accessibilityEnabled,
    required this.accessibilityConnected,
    required this.restrictedSettingsState,
    required this.ignoringBatteryOptimizations,
    required this.backgroundRunning,
    required this.overlayPermissionGranted,
    required this.bubbleRunning,
    required this.mcpRunning,
    required this.mcpEndpoint,
    required this.mcpToken,
  });

  final bool accessibilityEnabled;
  final bool accessibilityConnected;
  final String restrictedSettingsState;
  final bool ignoringBatteryOptimizations;
  final bool backgroundRunning;
  final bool overlayPermissionGranted;
  final bool bubbleRunning;
  final bool mcpRunning;
  final String mcpEndpoint;
  final String mcpToken;

  bool get accessibilityReady => accessibilityEnabled || accessibilityConnected;

  static const empty = SoulSystemStatus(
    accessibilityEnabled: false,
    accessibilityConnected: false,
    restrictedSettingsState: 'unknown',
    ignoringBatteryOptimizations: false,
    backgroundRunning: false,
    overlayPermissionGranted: false,
    bubbleRunning: false,
    mcpRunning: false,
    mcpEndpoint: '',
    mcpToken: '',
  );
}

class SoulBridge {
  static const _agentChannel = MethodChannel('soul/agent');
  static const _phoneChannel = MethodChannel('soul/phone');
  static const _backgroundChannel = MethodChannel('soul/background');
  static const _overlayChannel = MethodChannel('soul/overlay');

  static void attachAgentCallbacks({
    required void Function(SoulApprovalRequest req) onApprovalRequest,
    required void Function(String tool, String summary, String mood) onToolEvent,
    required void Function(String reason) onEmergencyStop,
  }) {
    _agentChannel.setMethodCallHandler((call) async {
      final args = (call.arguments as Map?) ?? const {};
      switch (call.method) {
        case 'onApprovalRequest':
          onApprovalRequest(
            SoulApprovalRequest(
              id: args['id']?.toString() ?? '',
              summary: args['summary']?.toString() ?? 'Confirm action',
              detail: args['detail']?.toString() ?? '',
            ),
          );
          break;
        case 'onToolEvent':
          onToolEvent(
            args['tool']?.toString() ?? 'tool',
            args['summary']?.toString() ?? '',
            args['mood']?.toString() ?? 'working',
          );
          break;
        case 'onEmergencyStop':
          onEmergencyStop(args['reason']?.toString() ?? 'Stopped');
          break;
      }
    });
  }

  static Future<SoulSystemStatus> getSystemStatus() async {
    try {
      final a11yEnabled = await _phoneChannel.invokeMethod<bool>('isAccessibilityEnabled') ?? false;
      final a11yConnected = await _phoneChannel.invokeMethod<bool>('isAccessibilityConnected') ?? false;
      final restricted = await _phoneChannel.invokeMethod<String>('getRestrictedSettingsState') ?? 'unknown';
      final battery = await _backgroundChannel.invokeMethod<bool>('isIgnoringBatteryOptimizations') ?? false;
      final bgRunning = await _backgroundChannel.invokeMethod<bool>('isBackgroundRunning') ?? false;
      final overlay = await _overlayChannel.invokeMethod<bool>('canDrawOverlays') ?? false;
      final bubbleRunning = await _overlayChannel.invokeMethod<bool>('isBubbleRunning') ?? false;
      final mcp = await _agentChannel.invokeMapMethod<String, dynamic>('getMcpInfo') ?? const {};

      return SoulSystemStatus(
        accessibilityEnabled: a11yEnabled,
        accessibilityConnected: a11yConnected,
        restrictedSettingsState: restricted,
        ignoringBatteryOptimizations: battery,
        backgroundRunning: bgRunning,
        overlayPermissionGranted: overlay,
        bubbleRunning: bubbleRunning,
        mcpRunning: mcp['running'] == true,
        mcpEndpoint: mcp['endpoint']?.toString() ?? '',
        mcpToken: mcp['token']?.toString() ?? '',
      );
    } on PlatformException {
      return SoulSystemStatus.empty;
    } on MissingPluginException {
      return SoulSystemStatus.empty;
    }
  }

  static Future<bool> resolveApproval(String id, bool approved) async =>
      (await _safeInvoke<bool>(_agentChannel, 'resolveApproval', {'id': id, 'approved': approved})) ?? false;

  static Future<void> emergencyStop() async {
    await _safeInvoke<bool>(_agentChannel, 'emergencyStop');
  }

  static Future<void> openAccessibilitySettings() async {
    await _safeInvoke<void>(_phoneChannel, 'openAccessibilitySettings');
  }

  static Future<void> openAppInfo() async {
    await _safeInvoke<void>(_phoneChannel, 'openAppInfo');
  }

  static Future<bool> startBackground({String status = 'Soul is active in the background'}) async =>
      (await _safeInvoke<bool>(_backgroundChannel, 'startBackground', {'status': status})) ?? false;

  static Future<void> stopBackground() async {
    await _safeInvoke<bool>(_backgroundChannel, 'stopBackground');
  }

  static Future<void> openBatteryOptimizationSettings() async {
    await _safeInvoke<void>(_backgroundChannel, 'openBatteryOptimizationSettings');
  }

  static Future<bool> startBubble({String mood = 'idle'}) async =>
      (await _safeInvoke<bool>(_overlayChannel, 'startBubble', {'mood': mood})) ?? false;

  static Future<void> stopBubble() async {
    await _safeInvoke<bool>(_overlayChannel, 'stopBubble');
  }

  static Future<void> setMood(SoulMood mood) async {
    await _safeInvoke<bool>(_overlayChannel, 'setMood', {'mood': mood.name});
  }

  static Future<void> openOverlaySettings() async {
    await _safeInvoke<void>(_overlayChannel, 'openOverlaySettings');
  }

  static Future<T?> _safeInvoke<T>(
    MethodChannel channel,
    String method, [
    Map<String, dynamic>? args,
  ]) async {
    try {
      return await channel.invokeMethod<T>(method, args);
    } on PlatformException {
      return null;
    } on MissingPluginException {
      return null;
    }
  }
}
