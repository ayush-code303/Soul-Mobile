import 'package:flutter/material.dart';
import '../services/soul_bridge.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({
    super.key,
    required this.status,
    required this.onRefresh,
  });

  final SoulSystemStatus status;
  final Future<void> Function() onRefresh;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Setup & Controls')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          _SectionCard(
            title: 'Accessibility & Phone Control',
            subtitle: status.accessibilityEnabled
                ? 'Enabled — ready for on-screen automation.'
                : 'Required so Soul can read the screen and tap safely with your approval.',
            icon: Icons.accessibility_new_rounded,
            ok: status.accessibilityEnabled,
            actionLabel: status.accessibilityEnabled ? 'Manage' : 'Enable',
            onAction: () async {
              await SoulBridge.openAccessibilitySettings();
              await onRefresh();
            },
            secondaryLabel: 'App Info (Restricted Settings)',
            onSecondary: SoulBridge.openAppInfo,
          ),
          const SizedBox(height: 12),
          _SectionCard(
            title: 'Background Running',
            subtitle: status.ignoringBatteryOptimizations
                ? 'Battery optimization disabled for reliable background tasks.'
                : 'Allow unrestricted battery so Android does not stop Soul mid-task.',
            icon: Icons.bolt_rounded,
            ok: status.ignoringBatteryOptimizations,
            actionLabel: 'Open Settings',
            onAction: () async {
              await SoulBridge.openBatteryOptimizationSettings();
              await onRefresh();
            },
          ),
          const SizedBox(height: 12),
          _SectionCard(
            title: 'Floating Companion Overlay',
            subtitle: status.overlayPermissionGranted
                ? 'Granted — Soul can float over other apps.'
                : 'Let the animated Soul figure appear over other apps while working.',
            icon: Icons.layers_rounded,
            ok: status.overlayPermissionGranted,
            actionLabel: status.overlayPermissionGranted ? 'Manage' : 'Grant',
            onAction: () async {
              await SoulBridge.openOverlaySettings();
              await onRefresh();
            },
          ),
        ],
      ),
    );
  }
}

class _SectionCard extends StatelessWidget {
  const _SectionCard({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.ok,
    required this.actionLabel,
    required this.onAction,
    this.secondaryLabel,
    this.onSecondary,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final bool ok;
  final String actionLabel;
  final VoidCallback onAction;
  final String? secondaryLabel;
  final VoidCallback? onSecondary;

  @override
  Widget build(BuildContext context) {
    final badgeColor = ok ? const Color(0xFF34D399) : const Color(0xFFFBBF24);
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(icon, color: badgeColor),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    title,
                    style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                  ),
                ),
                Icon(
                  ok ? Icons.check_circle_rounded : Icons.warning_amber_rounded,
                  color: badgeColor,
                  size: 20,
                ),
              ],
            ),
            const SizedBox(height: 8),
            Text(subtitle, style: const TextStyle(color: Colors.white70, height: 1.35)),
            const SizedBox(height: 12),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                FilledButton(
                  onPressed: onAction,
                  child: Text(actionLabel),
                ),
                if (secondaryLabel != null && onSecondary != null)
                  OutlinedButton(
                    onPressed: onSecondary,
                    child: Text(secondaryLabel!),
                  ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
