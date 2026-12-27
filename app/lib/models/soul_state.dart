enum SoulMood {
  idle('idle', 'Idle'),
  thinking('thinking', 'Thinking'),
  working('typing', 'Working'),
  needsApproval('notification', 'Needs OK'),
  happy('happy', 'Done'),
  sleeping('sleeping', 'Resting'),
  error('error', 'Alert');

  const SoulMood(this.animationKey, this.label);
  final String animationKey;
  final String label;
}

class SoulProviderOption {
  const SoulProviderOption({
    required this.id,
    required this.name,
    required this.subtitle,
    required this.badge,
  });

  final String id;
  final String name;
  final String subtitle;
  final String badge;
}

const kSoulProviders = <SoulProviderOption>[
  SoulProviderOption(
    id: 'antigravity',
    name: 'Antigravity CLI',
    subtitle: 'Google account · On-device agent runner',
    badge: 'Recommended',
  ),
  SoulProviderOption(
    id: 'opencode',
    name: 'OpenCode',
    subtitle: 'Free models available · No account required',
    badge: 'Free',
  ),
  SoulProviderOption(
    id: 'claude',
    name: 'Claude Code',
    subtitle: 'Anthropic plan or API key',
    badge: 'CLI',
  ),
  SoulProviderOption(
    id: 'codex',
    name: 'Codex',
    subtitle: 'OpenAI ChatGPT plan or API key',
    badge: 'CLI',
  ),
  SoulProviderOption(
    id: 'copilot',
    name: 'GitHub Copilot',
    subtitle: 'GitHub Copilot plan (Free supported)',
    badge: 'CLI',
  ),
  SoulProviderOption(
    id: 'openai_compat',
    name: 'Custom / Local Server',
    subtitle: 'Ollama, LM Studio, DeepSeek, or OpenRouter',
    badge: 'API',
  ),
];

class SoulChatMessage {
  const SoulChatMessage({
    required this.isUser,
    required this.text,
    this.toolSummary,
    this.needsApproval = false,
  });

  final bool isUser;
  final String text;
  final String? toolSummary;
  final bool needsApproval;
}
