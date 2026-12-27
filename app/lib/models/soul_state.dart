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
    this.defaultBaseUrl = '',
    this.defaultModel = '',
    this.supportsDirectApi = false,
  });

  final String id;
  final String name;
  final String subtitle;
  final String badge;
  final String defaultBaseUrl;
  final String defaultModel;
  final bool supportsDirectApi;
}

const kSoulProviders = <SoulProviderOption>[
  SoulProviderOption(
    id: 'openai_compat',
    name: 'OpenAI-Compatible API',
    subtitle: 'OpenAI, DeepSeek, OpenRouter, or custom endpoint',
    badge: 'Live',
    defaultBaseUrl: 'https://api.deepseek.com/v1',
    defaultModel: 'deepseek-chat',
    supportsDirectApi: true,
  ),
  SoulProviderOption(
    id: 'ollama',
    name: 'Ollama / LM Studio',
    subtitle: 'Local LAN model server on your PC',
    badge: 'Local',
    defaultBaseUrl: 'http://192.168.1.10:11434/v1',
    defaultModel: 'llama3.2',
    supportsDirectApi: true,
  ),
  SoulProviderOption(
    id: 'antigravity',
    name: 'Antigravity CLI',
    subtitle: 'Google account · Embedded runtime adapter',
    badge: 'CLI',
  ),
  SoulProviderOption(
    id: 'opencode',
    name: 'OpenCode',
    subtitle: 'Free models available · Embedded runtime',
    badge: 'CLI',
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
    subtitle: 'OpenAI plan or API key',
    badge: 'CLI',
  ),
];

class SoulApiConfig {
  const SoulApiConfig({
    this.baseUrl = 'https://api.deepseek.com/v1',
    this.apiKey = '',
    this.model = 'deepseek-chat',
  });

  final String baseUrl;
  final String apiKey;
  final String model;

  bool get isConfigured => baseUrl.trim().isNotEmpty && model.trim().isNotEmpty;

  SoulApiConfig copyWith({String? baseUrl, String? apiKey, String? model}) =>
      SoulApiConfig(
        baseUrl: baseUrl ?? this.baseUrl,
        apiKey: apiKey ?? this.apiKey,
        model: model ?? this.model,
      );
}

class SoulApprovalRequest {
  const SoulApprovalRequest({
    required this.id,
    required this.summary,
    required this.detail,
  });

  final String id;
  final String summary;
  final String detail;
}

class SoulToolStep {
  const SoulToolStep({
    required this.tool,
    required this.summary,
    this.isError = false,
  });

  final String tool;
  final String summary;
  final bool isError;
}

class SoulChatMessage {
  const SoulChatMessage({
    required this.isUser,
    required this.text,
    this.steps = const [],
    this.badge,
    this.isError = false,
  });

  final bool isUser;
  final String text;
  final List<SoulToolStep> steps;
  final String? badge;
  final bool isError;
}

class SoulRoutine {
  const SoulRoutine({
    required this.id,
    required this.title,
    required this.description,
    required this.prompt,
  });

  final String id;
  final String title;
  final String description;
  final String prompt;
}

const kDefaultRoutines = <SoulRoutine>[
  SoulRoutine(
    id: 'inspect_screen',
    title: 'Read current screen',
    description: 'Inspect visible buttons, labels, and layout via Accessibility.',
    prompt: 'Read my current screen and summarize what is visible.',
  ),
  SoulRoutine(
    id: 'list_apps',
    title: 'List installed apps',
    description: 'Discover launchable apps available for phone automation.',
    prompt: 'List the apps I can launch on this phone.',
  ),
  SoulRoutine(
    id: 'open_youtube',
    title: 'Open YouTube',
    description: 'Launch YouTube and inspect the home feed.',
    prompt: 'Open YouTube and read what is on screen.',
  ),
  SoulRoutine(
    id: 'go_home',
    title: 'Return home',
    description: 'Navigate cleanly back to the Android home screen.',
    prompt: 'Go to the home screen and tell me when done.',
  ),
];
