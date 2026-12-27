import 'package:flutter/material.dart';
import '../models/soul_state.dart';
import '../services/soul_bridge.dart';
import '../widgets/soul_companion.dart';
import 'settings_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> with WidgetsBindingObserver {
  final _inputController = TextEditingController();
  SoulMood _mood = SoulMood.idle;
  SoulProviderOption _provider = kSoulProviders.first;
  SoulSystemStatus _status = SoulSystemStatus.empty;

  final List<SoulChatMessage> _messages = [
    const SoulChatMessage(
      isUser: false,
      text: 'Hi! I am Soul — your mobile automation assistant. Phase 1 is live with animated companion states, Accessibility & background setup, and cloud APK builds.',
      toolSummary: 'Ready · Phase 1 foundation',
    ),
  ];

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _refreshStatus();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _inputController.dispose();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _refreshStatus();
    }
  }

  Future<void> _refreshStatus() async {
    final s = await SoulBridge.getSystemStatus();
    if (mounted) setState(() => _status = s);
  }

  void _sendPrompt() {
    final text = _inputController.text.trim();
    if (text.isEmpty) return;
    _inputController.clear();
    setState(() {
      _messages.add(SoulChatMessage(isUser: true, text: text));
      _mood = SoulMood.thinking;
    });

    Future.delayed(const Duration(milliseconds: 900), () {
      if (!mounted) return;
      setState(() => _mood = SoulMood.working);
    });

    Future.delayed(const Duration(milliseconds: 1900), () {
      if (!mounted) return;
      setState(() {
        _mood = SoulMood.happy;
        _messages.add(
          SoulChatMessage(
            isUser: false,
            text:
                'Queued for ${_provider.name}: "$text". On-device execution & local MCP phone tools connect in Phase 2–4.',
            toolSummary: 'Provider: ${_provider.name} · Preview mode',
          ),
        );
      });
    });
  }

  void _pickProvider() {
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: const Color(0xFF141722),
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => SafeArea(
        child: ListView(
          shrinkWrap: true,
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 24),
          children: [
            const Text(
              'Select Provider',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700),
            ),
            const SizedBox(height: 12),
            for (final opt in kSoulProviders)
              ListTile(
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
                selected: opt.id == _provider.id,
                selectedTileColor: const Color(0xFF232741),
                title: Text(opt.name),
                subtitle: Text(opt.subtitle),
                trailing: Chip(
                  label: Text(opt.badge, style: const TextStyle(fontSize: 11)),
                  visualDensity: VisualDensity.compact,
                ),
                onTap: () {
                  setState(() => _provider = opt);
                  Navigator.pop(ctx);
                },
              ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            const Text('Soul', style: TextStyle(fontWeight: FontWeight.w800)),
            const SizedBox(width: 8),
            InkWell(
              borderRadius: BorderRadius.circular(999),
              onTap: _pickProvider,
              child: Container(
                padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                decoration: BoxDecoration(
                  color: const Color(0xFF1E2233),
                  borderRadius: BorderRadius.circular(999),
                  border: Border.all(color: const Color(0xFF2E344D)),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      _provider.name,
                      style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
                    ),
                    const Icon(Icons.keyboard_arrow_down, size: 16),
                  ],
                ),
              ),
            ),
          ],
        ),
        actions: [
          IconButton(
            tooltip: 'Settings',
            icon: const Icon(Icons.tune_rounded),
            onPressed: () async {
              await Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => SettingsScreen(
                    status: _status,
                    onRefresh: _refreshStatus,
                  ),
                ),
              );
              _refreshStatus();
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // Animated Soul companion header card
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
                child: Row(
                  children: [
                    SoulCompanion(mood: _mood, size: 84),
                    const SizedBox(width: 14),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'Status: ${_mood.label}',
                            style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w700),
                          ),
                          const SizedBox(height: 6),
                          Wrap(
                            spacing: 6,
                            runSpacing: 4,
                            children: [
                              _StatusPill(
                                label: _status.accessibilityEnabled
                                    ? 'Accessibility On'
                                    : 'Accessibility Off',
                                ok: _status.accessibilityEnabled,
                              ),
                              _StatusPill(
                                label: _status.ignoringBatteryOptimizations
                                    ? 'Background Ready'
                                    : 'Battery Restricted',
                                ok: _status.ignoringBatteryOptimizations,
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),

          // Mood preview chips (tap to test companion animations)
          SizedBox(
            height: 36,
            child: ListView(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.symmetric(horizontal: 16),
              children: [
                for (final m in SoulMood.values)
                  Padding(
                    padding: const EdgeInsets.only(right: 8),
                    child: ChoiceChip(
                      label: Text(m.label, style: const TextStyle(fontSize: 12)),
                      selected: _mood == m,
                      onSelected: (_) => setState(() => _mood = m),
                      visualDensity: VisualDensity.compact,
                    ),
                  ),
              ],
            ),
          ),

          const SizedBox(height: 8),

          // Chat list
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              itemCount: _messages.length,
              itemBuilder: (context, index) {
                final msg = _messages[index];
                return Align(
                  alignment: msg.isUser ? Alignment.centerRight : Alignment.centerLeft,
                  child: Container(
                    constraints: BoxConstraints(
                      maxWidth: MediaQuery.of(context).size.width * 0.82,
                    ),
                    margin: const EdgeInsets.only(bottom: 10),
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: msg.isUser ? scheme.primary : const Color(0xFF171A24),
                      borderRadius: BorderRadius.circular(18),
                      border: msg.isUser
                          ? null
                          : Border.all(color: const Color(0xFF252A38)),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        if (msg.toolSummary != null) ...[
                          Text(
                            msg.toolSummary!,
                            style: TextStyle(
                              fontSize: 11,
                              color: msg.isUser ? Colors.white70 : scheme.primary,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                          const SizedBox(height: 6),
                        ],
                        Text(
                          msg.text,
                          style: TextStyle(
                            color: msg.isUser ? Colors.white : const Color(0xFFEAECEF),
                            height: 1.38,
                          ),
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),

          // Composer bar
          SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.fromLTRB(16, 6, 16, 12),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _inputController,
                      onSubmitted: (_) => _sendPrompt(),
                      decoration: InputDecoration(
                        hintText: 'Ask Soul to do something…',
                        filled: true,
                        fillColor: const Color(0xFF171A24),
                        contentPadding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 12,
                        ),
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(24),
                          borderSide: const BorderSide(color: Color(0xFF252A38)),
                        ),
                        enabledBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(24),
                          borderSide: const BorderSide(color: Color(0xFF252A38)),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  FloatingActionButton.small(
                    onPressed: _sendPrompt,
                    backgroundColor: scheme.primary,
                    foregroundColor: Colors.white,
                    child: const Icon(Icons.arrow_upward_rounded),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _StatusPill extends StatelessWidget {
  const _StatusPill({required this.label, required this.ok});

  final String label;
  final bool ok;

  @override
  Widget build(BuildContext context) {
    final color = ok ? const Color(0xFF34D399) : const Color(0xFFFBBF24);
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.14),
        borderRadius: BorderRadius.circular(999),
        border: Border.all(color: color.withValues(alpha: 0.4)),
      ),
      child: Text(
        label,
        style: TextStyle(fontSize: 11, color: color, fontWeight: FontWeight.w600),
      ),
    );
  }
}
