# Flutter mobile client

Client mobile minimal (POC) qui consomme l'API via le Gateway.

## Pré-requis
- Flutter SDK installé

## Lancement
- Android emulator : `flutter run --dart-define=API_BASE=http://10.0.2.2:8080`
- iOS simulator : `flutter run --dart-define=API_BASE=http://localhost:8080`

Endpoints utilisés:
- `GET /api/beneficiaires`
- `GET /api/virements`
