import 'package:flutter/services.dart';

class SoulSystemStatus {
  const SoulSystemStatus({
    required this.accessibilityEnabled,
    required this.ignoringBatteryOptimizations,
    required this.overlayPermissionGranted,
  });

  final bool accessibilityEnabled;
  final bool ignoringBatteryOptimizations;
  final bool overlayPermissionGranted;

  static const empty = SoulSystemStatus(
    accessibilityEnabled: false,
    ignoringBatteryOptimizations: false,
    overlayPermissionGranted: false,
  );
}

class SoulBridge {
  static const _phoneChannel = MethodChannel('soul/phone');
  static const _backgroundChannel = MethodChannel('soul/background');
  static const _overlayChannel = MethodChannel('soul/overlay');

  static Future<SoulSystemStatus> getSystemStatus() async {
    try {
      final a11y = await _phoneChannel.invokeMethod<bool>('isAccessibilityEnabled') ?? false;
      final battery = await _backgroundChannel.invokeMethod<bool>('isIgnoringBatteryOptimizations') ?? false;
      final overlay = await _overlayChannel.invokeMethod<bool>('canDrawOverlays') ?? false;
      return SoulSystemStatus(
        accessibilityEnabled: a11y,
        ignoringBatteryOptimizations: battery,
        overlayPermissionGranted: overlay,
      );
    } on PlatformException {
      return SoulSystemStatus.empty;
    } on MissingPluginException {
      return SoulSystemStatus.empty;
    }
  }

  static Future<void> openAccessibilitySettings() async {
    await _safeInvoke(_phoneChannel, 'openAccessibilitySettings');
  }

  static Future<void> openBatteryOptimizationSettings() async {
    await _safeInvoke(_backgroundChannel, 'openBatteryOptimizationSettings');
  }

  static Future<void> openOverlaySettings() async {
    await _safeInvoke(_overlayChannel, 'openOverlaySettings');
  }

  static Future<void> openAppInfo() async {
    await _safeInvoke(_phoneChannel, 'openAppInfo');
  }

  static Future<void> _safeInvoke(MethodChannel channel, String method) async {
    try {
      await channel.invokeMethod<void>(method);
    } on PlatformException {
      // Ignored in preview/non-Android environments.
    } on MissingPluginException {
      // Ignored in preview/non-Android environments.
    }
  }
}
