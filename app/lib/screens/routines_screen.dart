import 'package:flutter/material.dart';
import '../models/soul_state.dart';

class RoutinesScreen extends StatelessWidget {
  const RoutinesScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Quick Routines')),
      body: ListView.separated(
        padding: const EdgeInsets.all(16),
        itemCount: kDefaultRoutines.length,
        separatorBuilder: (_, __) => const SizedBox(height: 10),
        itemBuilder: (context, index) {
          final routine = kDefaultRoutines[index];
          return Card(
            child: ListTile(
              contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
              leading: const CircleAvatar(
                backgroundColor: Color(0xFF232741),
                child: Icon(Icons.bolt_rounded, color: Color(0xFF7C6CF6)),
              ),
              title: Text(routine.title, style: const TextStyle(fontWeight: FontWeight.w700)),
              subtitle: Text(routine.description),
              trailing: const Icon(Icons.play_arrow_rounded),
              onTap: () => Navigator.pop(context, routine.prompt),
            ),
          );
        },
      ),
    );
  }
}
