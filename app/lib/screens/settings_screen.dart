import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/soul_state.dart';
import '../services/soul_bridge.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({
    super.key,
    required this.status,
    required this.apiConfig,
    required this.onRefresh,
  });

  final SoulSystemStatus status;
  final SoulApiConfig apiConfig;
  final Future<void> Function() onRefresh;

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> with WidgetsBindingObserver {
  late SoulSystemStatus _status;
  late TextEditingController _baseUrlCtrl;
  late TextEditingController _modelCtrl;
  late TextEditingController _apiKeyCtrl;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _status = widget.status;
    _baseUrlCtrl = TextEditingController(text: widget.apiConfig.baseUrl);
    _modelCtrl = TextEditingController(text: widget.apiConfig.model);
    _apiKeyCtrl = TextEditingController(text: widget.apiConfig.apiKey);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _baseUrlCtrl.dispose();
    _modelCtrl.dispose();
    _apiKeyCtrl.dispose();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _reload();
    }
  }

  Future<void> _reload() async {
    await widget.onRefresh();
    final latest = await SoulBridge.getSystemStatus();
    if (mounted) setState(() => _status = latest);
  }

  SoulApiConfig get _currentConfig => SoulApiConfig(
        baseUrl: _baseUrlCtrl.text.trim(),
        model: _modelCtrl.text.trim(),
        apiKey: _apiKeyCtrl.text.trim(),
      );

  String _restrictedHint() {
    switch (_status.restrictedSettingsState) {
      case 'guarded':
        return 'Android 13+ restricted settings detected: tap the greyed-out switch once, then open App Info → ⋮ → Allow restricted settings.';
      case 'acknowledged':
        return 'Open App Info → ⋮ → Allow restricted settings, then enable Soul in Accessibility.';
      default:
        return 'Required so Soul can read the active screen and tap safely with your approval.';
    }
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop) Navigator.pop(context, _currentConfig);
      },
      child: Scaffold(
        appBar: AppBar(
          title: const Text('Setup & Controls'),
          leading: BackButton(
            onPressed: () => Navigator.pop(context, _currentConfig),
          ),
        ),
        body: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            _SectionCard(
              title: 'Accessibility & Phone Control',
              subtitle: _status.accessibilityConnected
                  ? 'Connected and ready for on-screen automation.'
                  : _restrictedHint(),
              icon: Icons.accessibility_new_rounded,
              ok: _status.accessibilityReady,
              primaryLabel: _status.accessibilityReady ? 'Manage' : 'Enable',
              onPrimary: () async {
                await SoulBridge.openAccessibilitySettings();
                await _reload();
              },
              secondaryLabel: 'App Info',
              onSecondary: SoulBridge.openAppInfo,
            ),
            const SizedBox(height: 12),
            _SectionCard(
              title: 'Floating Soul Bubble',
              subtitle: _status.bubbleRunning
                  ? 'Active — drag to snap to edges, tap to open, long-press to dismiss.'
                  : _status.overlayPermissionGranted
                      ? 'Permission granted. Start the floating glass bubble overlay.'
                      : 'Grant overlay permission so the Soul bubble can float over other apps.',
              icon: Icons.bubble_chart_rounded,
              ok: _status.bubbleRunning,
              primaryLabel: _status.bubbleRunning
                  ? 'Stop Bubble'
                  : _status.overlayPermissionGranted
                      ? 'Start Bubble'
                      : 'Grant Permission',
              onPrimary: () async {
                if (_status.bubbleRunning) {
                  await SoulBridge.stopBubble();
                } else if (_status.overlayPermissionGranted) {
                  await SoulBridge.startBubble();
                } else {
                  await SoulBridge.openOverlaySettings();
                }
                await _reload();
              },
            ),
            const SizedBox(height: 12),
            _SectionCard(
              title: 'Background Running',
              subtitle: _status.backgroundRunning
                  ? 'Foreground service active with persistent notification and Stop button.'
                  : 'Keep Soul alive across app switches and disable battery limits for best reliability.',
              icon: Icons.bolt_rounded,
              ok: _status.backgroundRunning && _status.ignoringBatteryOptimizations,
              primaryLabel: _status.backgroundRunning ? 'Stop Service' : 'Start Service',
              onPrimary: () async {
                if (_status.backgroundRunning) {
                  await SoulBridge.stopBackground();
                } else {
                  await SoulBridge.startBackground();
                }
                await _reload();
              },
              secondaryLabel: 'Battery Settings',
              onSecondary: () async {
                await SoulBridge.openBatteryOptimizationSettings();
                await _reload();
              },
            ),
            const SizedBox(height: 12),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Row(
                      children: [
                        Icon(Icons.smart_toy_rounded, color: Color(0xFF38BDF8)),
                        SizedBox(width: 10),
                        Text(
                          'Providers & API Settings',
                          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: _baseUrlCtrl,
                      decoration: const InputDecoration(
                        labelText: 'Base URL (OpenAI-compatible)',
                        hintText: 'https://api.deepseek.com/v1',
                        border: OutlineInputBorder(),
                      ),
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      controller: _modelCtrl,
                      decoration: const InputDecoration(
                        labelText: 'Model Name',
                        hintText: 'deepseek-chat or llama3.2',
                        border: OutlineInputBorder(),
                      ),
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      controller: _apiKeyCtrl,
                      obscureText: true,
                      decoration: const InputDecoration(
                        labelText: 'API Key (leave empty for Ollama / LM Studio)',
                        border: OutlineInputBorder(),
                      ),
                    ),
                    const SizedBox(height: 10),
                    FilledButton.icon(
                      onPressed: () {
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(content: Text('Provider settings saved for this session')),
                        );
                        Navigator.pop(context, _currentConfig);
                      },
                      icon: const Icon(Icons.save_rounded),
                      label: const Text('Save & Return'),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Icon(
                          Icons.hub_rounded,
                          color: _status.mcpRunning ? const Color(0xFF34D399) : Colors.white54,
                        ),
                        const SizedBox(width: 10),
                        const Text(
                          'Local MCP Tool Server',
                          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      _status.mcpRunning
                          ? 'Listening on ${_status.mcpEndpoint} (loopback only, token-protected)'
                          : 'Not started in this environment.',
                      style: const TextStyle(color: Colors.white70),
                    ),
                    if (_status.mcpRunning) ...[
                      const SizedBox(height: 10),
                      Wrap(
                        spacing: 8,
                        children: [
                          OutlinedButton.icon(
                            onPressed: () {
                              Clipboard.setData(ClipboardData(text: _status.mcpEndpoint));
                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(content: Text('MCP URL copied')),
                              );
                            },
                            icon: const Icon(Icons.copy, size: 16),
                            label: const Text('Copy URL'),
                          ),
                          OutlinedButton.icon(
                            onPressed: () {
                              Clipboard.setData(ClipboardData(text: _status.mcpToken));
                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(content: Text('MCP Bearer token copied')),
                              );
                            },
                            icon: const Icon(Icons.key, size: 16),
                            label: const Text('Copy Token'),
                          ),
                        ],
                      ),
                    ],
                  ],
                ),
              ),
            ),
          ],
        ),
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
    required this.primaryLabel,
    required this.onPrimary,
    this.secondaryLabel,
    this.onSecondary,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final bool ok;
  final String primaryLabel;
  final VoidCallback onPrimary;
  final String? secondaryLabel;
  final VoidCallback? onSecondary;

  @override
  Widget build(BuildContext context) {
    final color = ok ? const Color(0xFF34D399) : const Color(0xFFFBBF24);
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(icon, color: color),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    title,
                    style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                  ),
                ),
                Icon(
                  ok ? Icons.check_circle_rounded : Icons.warning_amber_rounded,
                  color: color,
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
                FilledButton(onPressed: onPrimary, child: Text(primaryLabel)),
                if (secondaryLabel != null && onSecondary != null)
                  OutlinedButton(onPressed: onSecondary, child: Text(secondaryLabel!)),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
