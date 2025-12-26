import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(const BankPocApp());
}

class BankPocApp extends StatelessWidget {
  const BankPocApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Bank POC',
      theme: ThemeData(useMaterial3: true),
      home: const HomePage(),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final String apiBase = const String.fromEnvironment('API_BASE', defaultValue: 'http://10.0.2.2:8080');

  List<dynamic> beneficiaries = const [];
  List<dynamic> transfers = const [];
  String? error;

  @override
  void initState() {
    super.initState();
    refreshAll();
  }

  Future<void> refreshAll() async {
    setState(() {
      error = null;
    });

    try {
      final bRes = await http.get(Uri.parse('$apiBase/api/beneficiaires'));
      final tRes = await http.get(Uri.parse('$apiBase/api/virements'));

      if (bRes.statusCode ~/ 100 != 2) {
        throw Exception('Beneficiaries: ${bRes.statusCode}');
      }
      if (tRes.statusCode ~/ 100 != 2) {
        throw Exception('Transfers: ${tRes.statusCode}');
      }

      setState(() {
        beneficiaries = jsonDecode(bRes.body) as List<dynamic>;
        transfers = jsonDecode(tRes.body) as List<dynamic>;
      });
    } catch (e) {
      setState(() {
        error = e.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Bank POC (Mobile)'),
        actions: [
          IconButton(
            onPressed: refreshAll,
            icon: const Icon(Icons.refresh),
          )
        ],
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: error != null
            ? Text('Erreur: $error')
            : ListView(
                children: [
                  Text('API: $apiBase'),
                  const SizedBox(height: 16),
                  const Text('Bénéficiaires', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                  ...beneficiaries.map((b) => Text('#${b['id']} ${b['prenom']} ${b['nom']} ${b['type']} ${b['rib']}')),
                  const SizedBox(height: 16),
                  const Text('Virements', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                  ...transfers.map((t) => Text('#${t['id']} beneficiaryId=${t['beneficiaryId']} montant=${t['montant']} type=${t['type']}')),
                ],
              ),
      ),
    );
  }
}
