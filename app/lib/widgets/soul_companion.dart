import 'dart:async';
import 'dart:convert';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/soul_state.dart';

class _SpriteAnimSpec {
  const _SpriteAnimSpec({
    required this.sheet,
    required this.frameW,
    required this.frameH,
    required this.cols,
    required this.frames,
  });

  final String sheet;
  final int frameW;
  final int frameH;
  final int cols;
  final List<_SpriteFrame> frames;
}

class _SpriteFrame {
  const _SpriteFrame({required this.index, required this.ms});
  final int index;
  final int ms;
}

class SoulCompanion extends StatefulWidget {
  const SoulCompanion({
    super.key,
    required this.mood,
    this.size = 96,
  });

  final SoulMood mood;
  final double size;

  @override
  State<SoulCompanion> createState() => _SoulCompanionState();
}

class _SoulCompanionState extends State<SoulCompanion> {
  static const _packBase = 'assets/companion/soul-whale';
  Map<String, _SpriteAnimSpec> _specs = {};
  final Map<String, ui.Image> _sheets = {};
  Timer? _timer;
  int _framePos = 0;

  @override
  void initState() {
    super.initState();
    _loadPack();
  }

  @override
  void didUpdateWidget(covariant SoulCompanion oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.mood != widget.mood) {
      _framePos = 0;
      _ensureSheetAndRestart();
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    for (final img in _sheets.values) {
      img.dispose();
    }
    super.dispose();
  }

  Future<void> _loadPack() async {
    try {
      final raw = await rootBundle.loadString('$_packBase/pack.json');
      final json = jsonDecode(raw) as Map<String, dynamic>;
      final anims = json['animations'] as Map<String, dynamic>;
      final parsed = <String, _SpriteAnimSpec>{};
      for (final entry in anims.entries) {
        final m = entry.value as Map<String, dynamic>;
        final framesJson = m['frames'] as List<dynamic>;
        parsed[entry.key] = _SpriteAnimSpec(
          sheet: m['sheet'] as String,
          frameW: m['frameW'] as int,
          frameH: m['frameH'] as int,
          cols: m['cols'] as int,
          frames: framesJson
              .map((f) => _SpriteFrame(
                    index: (f as Map<String, dynamic>)['i'] as int,
                    ms: f['ms'] as int,
                  ))
              .toList(),
        );
      }
      if (!mounted) return;
      _specs = parsed;
      await _ensureSheetAndRestart();
    } catch (_) {
      // Fallback handled in build().
    }
  }

  _SpriteAnimSpec? get _activeSpec =>
      _specs[widget.mood.animationKey] ?? _specs['idle'];

  Future<void> _ensureSheetAndRestart() async {
    _timer?.cancel();
    final spec = _activeSpec;
    if (spec == null) return;

    if (!_sheets.containsKey(spec.sheet)) {
      final data = await rootBundle.load('$_packBase/${spec.sheet}');
      final codec = await ui.instantiateImageCodec(data.buffer.asUint8List());
      final frame = await codec.getNextFrame();
      if (!mounted) {
        frame.image.dispose();
        return;
      }
      _sheets[spec.sheet] = frame.image;
    }

    if (!mounted) return;
    setState(() {});
    _scheduleNextFrame();
  }

  void _scheduleNextFrame() {
    _timer?.cancel();
    final spec = _activeSpec;
    if (spec == null || spec.frames.isEmpty) return;
    final delay = spec.frames[_framePos % spec.frames.length].ms.clamp(33, 250);
    _timer = Timer(Duration(milliseconds: delay), () {
      if (!mounted) return;
      setState(() {
        _framePos = (_framePos + 1) % spec.frames.length;
      });
      _scheduleNextFrame();
    });
  }

  @override
  Widget build(BuildContext context) {
    final spec = _activeSpec;
    final sheet = spec != null ? _sheets[spec.sheet] : null;
    if (spec == null || sheet == null || spec.frames.isEmpty) {
      return SizedBox(
        width: widget.size,
        height: widget.size,
        child: Center(
          child: Icon(
            Icons.auto_awesome,
            size: widget.size * 0.48,
            color: Theme.of(context).colorScheme.primary,
          ),
        ),
      );
    }

    final frameIndex = spec.frames[_framePos % spec.frames.length].index;
    return SizedBox(
      width: widget.size,
      height: widget.size,
      child: CustomPaint(
        painter: _SpritePainter(
          image: sheet,
          frameW: spec.frameW,
          frameH: spec.frameH,
          cols: spec.cols,
          frameIndex: frameIndex,
        ),
      ),
    );
  }
}

class _SpritePainter extends CustomPainter {
  const _SpritePainter({
    required this.image,
    required this.frameW,
    required this.frameH,
    required this.cols,
    required this.frameIndex,
  });

  final ui.Image image;
  final int frameW;
  final int frameH;
  final int cols;
  final int frameIndex;

  @override
  void paint(Canvas canvas, Size size) {
    final col = frameIndex % cols;
    final row = frameIndex ~/ cols;
    final src = Rect.fromLTWH(
      (col * frameW).toDouble(),
      (row * frameH).toDouble(),
      frameW.toDouble(),
      frameH.toDouble(),
    );

    final aspect = frameW / frameH;
    double drawW = size.width;
    double drawH = size.width / aspect;
    if (drawH > size.height) {
      drawH = size.height;
      drawW = size.height * aspect;
    }
    final dst = Rect.fromLTWH(
      (size.width - drawW) / 2,
      size.height - drawH,
      drawW,
      drawH,
    );

    canvas.drawImageRect(
      image,
      src,
      dst,
      Paint()..filterQuality = FilterQuality.none,
    );
  }

  @override
  bool shouldRepaint(covariant _SpritePainter oldDelegate) =>
      oldDelegate.image != image || oldDelegate.frameIndex != frameIndex;
}
