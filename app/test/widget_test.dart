import 'package:flutter_test/flutter_test.dart';
import 'package:soul_mobile/main.dart';

void main() {
  testWidgets('SoulMobileApp renders home screen', (WidgetTester tester) async {
    await tester.pumpWidget(const SoulMobileApp());
    await tester.pump(const Duration(milliseconds: 100));
    expect(find.text('Soul'), findsOneWidget);
  });
}
