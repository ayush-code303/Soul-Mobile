import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/soul_state.dart';
import '../services/soul_agent_engine.dart';
import '../services/soul_bridge.dart';
import '../widgets/soul_companion.dart';
import 'routines_screen.dart';
import 'settings_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> with WidgetsBindingObserver {
  final _inputController = TextEditingController();
  final _scrollController = ScrollController();
  final _engine = SoulAgentEngine();

  SoulMood _mood = SoulMood.idle;
  SoulProviderOption _provider = kSoulProviders.first;
  SoulApiConfig _apiConfig = const SoulApiConfig();
  SoulSystemStatus _status = SoulSystemStatus.empty;
  SoulApprovalRequest? _pendingApproval;
  final List<SoulToolStep> _liveSteps = [];
  bool _running = false;
  bool _cancelled = false;

  final List<SoulChatMessage> _messages = [
    const SoulChatMessage(
      isUser: false,
      badge: 'Soul · Ready',
      text:
          'Hi! I am Soul — your mobile automation assistant. Grant Accessibility in Setup, choose a provider (OpenAI-compatible, DeepSeek, OpenRouter, Ollama, or Antigravity CLI), and ask me to inspect or control your phone safely.',
    ),
  ];

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    SoulBridge.attachAgentCallbacks(
      onApprovalRequest: (req) {
        if (!mounted) return;
        setState(() {
          _pendingApproval = req;
          _mood = SoulMood.needsApproval;
        });
      },
      onToolEvent: (tool, summary, moodStr) {
        if (!mounted) return;
        final mapped = SoulMood.values.firstWhere(
          (m) => m.name == moodStr || m.animationKey == moodStr,
          orElse: () => SoulMood.working,
        );
        setState(() {
          _mood = mapped;
          if (summary.isNotEmpty) {
            _liveSteps.add(SoulToolStep(tool: tool, summary: summary));
          }
        });
      },
      onEmergencyStop: (reason) {
        if (!mounted) return;
        setState(() {
          _cancelled = true;
          _running = false;
          _pendingApproval = null;
          _mood = SoulMood.idle;
          _messages.add(
            SoulChatMessage(
              isUser: false,
              badge: 'Emergency Stop',
              text: reason,
              isError: true,
            ),
          );
        });
      },
    );
    _refreshStatus();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _inputController.dispose();
    _scrollController.dispose();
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

  void _setMood(SoulMood mood) {
    setState(() => _mood = mood);
    SoulBridge.setMood(mood);
  }

  void _scrollToBottom() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!_scrollController.hasClients) return;
      _scrollController.animateTo(
        _scrollController.position.maxScrollExtent,
        duration: const Duration(milliseconds: 240),
        curve: Curves.easeOut,
      );
    });
  }

  Future<void> _sendPrompt([String? preset]) async {
    final text = (preset ?? _inputController.text).trim();
    if (text.isEmpty || _running) return;
    if (preset == null) _inputController.clear();

    setState(() {
      _messages.add(SoulChatMessage(isUser: true, text: text));
      _liveSteps.clear();
      _running = true;
      _cancelled = false;
      _mood = SoulMood.thinking;
    });
    SoulBridge.setMood(SoulMood.thinking);
    _scrollToBottom();

    final result = await _engine.runTurn(
      prompt: text,
      provider: _provider,
      apiConfig: _apiConfig,
      onMood: (m) {
        if (mounted) _setMood(m);
      },
      onStep: (step) {
        if (!mounted) return;
        setState(() {
          _liveSteps.add(step);
        });
        _scrollToBottom();
      },
      isCancelled: () => _cancelled,
    );

    if (!mounted) return;
    if (_cancelled) {
      setState(() {
        _running = false;
        _pendingApproval = null;
        _liveSteps.clear();
      });
      return;
    }
    setState(() {
      _running = false;
      _pendingApproval = null;
      _messages.add(
        SoulChatMessage(
          isUser: false,
          badge: _provider.name,
          text: result.reply,
          steps: result.steps,
          isError: result.isError,
        ),
      );
      _liveSteps.clear();
    });
    _scrollToBottom();
  }

  Future<void> _stopRun() async {
    setState(() {
      _cancelled = true;
      _running = false;
      _pendingApproval = null;
    });
    _setMood(SoulMood.idle);
    await SoulBridge.emergencyStop();
  }

  Future<void> _answerApproval(bool approved) async {
    final req = _pendingApproval;
    if (req == null) return;
    setState(() => _pendingApproval = null);
    _setMood(approved ? SoulMood.working : SoulMood.idle);
    await SoulBridge.resolveApproval(req.id, approved);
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
              'Select AI Provider',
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
                  setState(() {
                    _provider = opt;
                    if (opt.defaultBaseUrl.isNotEmpty) {
                      _apiConfig = _apiConfig.copyWith(
                        baseUrl: opt.defaultBaseUrl,
                        model: opt.defaultModel,
                      );
                    }
                  });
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
            ClipOval(
              child: Image.asset(
                'assets/brand/soul_bubble.png',
                width: 30,
                height: 30,
                fit: BoxFit.cover,
              ),
            ),
            const SizedBox(width: 8),
            const Text('Soul', style: TextStyle(fontWeight: FontWeight.w800)),
            const SizedBox(width: 8),
            Flexible(
              child: InkWell(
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
                      Flexible(
                        child: Text(
                          _provider.name,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
                        ),
                      ),
                      const Icon(Icons.keyboard_arrow_down, size: 16),
                    ],
                  ),
                ),
              ),
            ),
          ],
        ),
        actions: [
          IconButton(
            tooltip: 'Routines',
            icon: const Icon(Icons.bolt_rounded),
            onPressed: () async {
              final prompt = await Navigator.push<String>(
                context,
                MaterialPageRoute(builder: (_) => const RoutinesScreen()),
              );
              if (prompt != null && prompt.isNotEmpty) {
                await _sendPrompt(prompt);
              }
            },
          ),
          IconButton(
            tooltip: 'Setup & Settings',
            icon: const Icon(Icons.tune_rounded),
            onPressed: () async {
              final updated = await Navigator.push<SoulApiConfig>(
                context,
                MaterialPageRoute(
                  builder: (_) => SettingsScreen(
                    status: _status,
                    apiConfig: _apiConfig,
                    onRefresh: _refreshStatus,
                  ),
                ),
              );
              if (updated != null && mounted) {
                setState(() => _apiConfig = updated);
              }
              await _refreshStatus();
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // Animated Soul companion status card
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(14, 10, 14, 10),
                child: Row(
                  children: [
                    SoulCompanion(mood: _mood, size: 78),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            children: [
                              Text(
                                'Soul · ${_mood.label}',
                                style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w700),
                              ),
                              const Spacer(),
                              if (_status.mcpRunning)
                                IconButton(
                                  visualDensity: VisualDensity.compact,
                                  tooltip: 'Copy MCP URL',
                                  icon: const Icon(Icons.hub_outlined, size: 18, color: Color(0xFF38BDF8)),
                                  onPressed: () {
                                    Clipboard.setData(ClipboardData(text: _status.mcpEndpoint));
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      const SnackBar(content: Text('Local MCP endpoint copied')),
                                    );
                                  },
                                ),
                            ],
                          ),
                          const SizedBox(height: 6),
                          Wrap(
                            spacing: 6,
                            runSpacing: 4,
                            children: [
                              _StatusPill(
                                label: _status.accessibilityConnected
                                    ? 'A11y Connected'
                                    : _status.accessibilityEnabled
                                        ? 'A11y On'
                                        : 'A11y Off',
                                ok: _status.accessibilityReady,
                              ),
                              _StatusPill(
                                label: _status.bubbleRunning ? 'Bubble Active' : 'Bubble Off',
                                ok: _status.bubbleRunning,
                              ),
                              _StatusPill(
                                label: _status.backgroundRunning ? 'BG On' : 'BG Off',
                                ok: _status.backgroundRunning,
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

          // Mood preview chips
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
                      onSelected: (_) => _setMood(m),
                      visualDensity: VisualDensity.compact,
                    ),
                  ),
              ],
            ),
          ),

          // Interactive native approval gate card
          if (_pendingApproval != null)
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 10, 16, 0),
              child: Card(
                color: const Color(0xFF281F12),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(18),
                  side: const BorderSide(color: Color(0xFFFBBF24)),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Row(
                        children: [
                          Icon(Icons.shield_outlined, color: Color(0xFFFBBF24), size: 20),
                          SizedBox(width: 8),
                          Text(
                            'Approval Required',
                            style: TextStyle(fontWeight: FontWeight.w700, color: Color(0xFFFBBF24)),
                          ),
                        ],
                      ),
                      const SizedBox(height: 6),
                      Text(_pendingApproval!.summary, style: const TextStyle(fontWeight: FontWeight.w600)),
                      if (_pendingApproval!.detail.isNotEmpty) ...[
                        const SizedBox(height: 4),
                        Text(_pendingApproval!.detail, style: const TextStyle(color: Colors.white70, fontSize: 12)),
                      ],
                      const SizedBox(height: 10),
                      Row(
                        children: [
                          Expanded(
                            child: OutlinedButton(
                              onPressed: () => _answerApproval(false),
                              child: const Text('Deny'),
                            ),
                          ),
                          const SizedBox(width: 10),
                          Expanded(
                            child: FilledButton(
                              onPressed: () => _answerApproval(true),
                              child: const Text('Approve'),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
            ),

          const SizedBox(height: 6),

          // Chat list
          Expanded(
            child: ListView.builder(
              controller: _scrollController,
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              itemCount: _messages.length + (_running ? 1 : 0),
              itemBuilder: (context, index) {
                if (_running && index == _messages.length) {
                  return _LiveProgressCard(steps: _liveSteps, onStop: _stopRun);
                }
                final msg = _messages[index];
                return _MessageBubble(message: msg, primary: scheme.primary);
              },
            ),
          ),

          // Quick prompt chips when idle
          if (!_running && _messages.length <= 2)
            SizedBox(
              height: 36,
              child: ListView(
                scrollDirection: Axis.horizontal,
                padding: const EdgeInsets.symmetric(horizontal: 16),
                children: [
                  for (final r in kDefaultRoutines)
                    Padding(
                      padding: const EdgeInsets.only(right: 8),
                      child: ActionChip(
                        label: Text(r.title, style: const TextStyle(fontSize: 12)),
                        onPressed: () => _sendPrompt(r.prompt),
                        visualDensity: VisualDensity.compact,
                      ),
                    ),
                ],
              ),
            ),

          // Composer bar
          SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _inputController,
                      onSubmitted: (_) => _sendPrompt(),
                      decoration: InputDecoration(
                        hintText: 'Ask Soul to inspect or control your phone…',
                        filled: true,
                        fillColor: const Color(0xFF171A24),
                        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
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
                    onPressed: _running ? _stopRun : () => _sendPrompt(),
                    backgroundColor: _running ? const Color(0xFFEF4444) : scheme.primary,
                    foregroundColor: Colors.white,
                    child: Icon(_running ? Icons.stop_rounded : Icons.arrow_upward_rounded),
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

class _MessageBubble extends StatelessWidget {
  const _MessageBubble({required this.message, required this.primary});

  final SoulChatMessage message;
  final Color primary;

  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: message.isUser ? Alignment.centerRight : Alignment.centerLeft,
      child: Container(
        constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.85),
        margin: const EdgeInsets.only(bottom: 10),
        padding: const EdgeInsets.all(14),
        decoration: BoxDecoration(
          color: message.isUser
              ? primary
              : message.isError
                  ? const Color(0xFF2B181C)
                  : const Color(0xFF171A24),
          borderRadius: BorderRadius.circular(18),
          border: message.isUser
              ? null
              : Border.all(
                  color: message.isError ? const Color(0xFF7F1D1D) : const Color(0xFF252A38),
                ),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            if (message.badge != null) ...[
              Text(
                message.badge!,
                style: TextStyle(
                  fontSize: 11,
                  color: message.isError ? const Color(0xFFFCA5A5) : const Color(0xFF93C5FD),
                  fontWeight: FontWeight.w600,
                ),
              ),
              const SizedBox(height: 6),
            ],
            if (message.steps.isNotEmpty) ...[
              ExpansionTile(
                tilePadding: EdgeInsets.zero,
                childrenPadding: const EdgeInsets.only(bottom: 6),
                dense: true,
                title: Text(
                  '${message.steps.length} tool step${message.steps.length == 1 ? '' : 's'}',
                  style: const TextStyle(fontSize: 12, color: Colors.white70),
                ),
                children: [
                  for (final s in message.steps)
                    Align(
                      alignment: Alignment.centerLeft,
                      child: Padding(
                        padding: const EdgeInsets.only(bottom: 4),
                        child: Text(
                          '• ${s.tool}: ${s.summary}',
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            fontSize: 11,
                            color: s.isError ? const Color(0xFFFCA5A5) : Colors.white60,
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ],
            Text(
              message.text,
              style: TextStyle(
                color: message.isUser ? Colors.white : const Color(0xFFEAECEF),
                height: 1.4,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _LiveProgressCard extends StatelessWidget {
  const _LiveProgressCard({required this.steps, required this.onStop});

  final List<SoulToolStep> steps;
  final VoidCallback onStop;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: 10),
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                const SizedBox(
                  width: 14,
                  height: 14,
                  child: CircularProgressIndicator(strokeWidth: 2),
                ),
                const SizedBox(width: 8),
                const Expanded(
                  child: Text('Soul is working…', style: TextStyle(fontWeight: FontWeight.w600)),
                ),
                TextButton(
                  onPressed: onStop,
                  child: const Text('Stop', style: TextStyle(color: Color(0xFFF87171))),
                ),
              ],
            ),
            for (final s in steps.take(5))
              Padding(
                padding: const EdgeInsets.only(top: 4),
                child: Text(
                  '• ${s.tool}: ${s.summary}',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontSize: 12, color: Colors.white70),
                ),
              ),
          ],
        ),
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
