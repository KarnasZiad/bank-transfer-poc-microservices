# Proposition de sécurisation (POC → production)

Objectif : sécuriser un SI distribué (microservices Spring Cloud) avec une approche standard, progressive, et maintenable.

## 1) Identité, authentification, autorisation

- **OIDC / OAuth2** : serveur d’identité (ex: Keycloak, Entra ID, Auth0).
- **Gateway = point d’entrée** : le `gateway-service` valide les JWT (Resource Server) et applique les règles d’accès.
- **RBAC** : rôles (ex: `ROLE_USER`, `ROLE_ADMIN`, `ROLE_SUPPORT`) et autorisations par route.
- **Scopes** (optionnel) : scopes `beneficiary:read`, `beneficiary:write`, `transfer:write`, etc.

Bonnes pratiques :
- Durées de vie courtes pour l’Access Token + refresh token géré côté client.
- Rotation des clés (JWKS) et validation via `issuer-uri`.

## 2) Sécurité inter-services

Choix recommandé :
- **JWT relay** : le gateway propage le token (ou un token échangé) vers les services internes.
- **mTLS (optionnel mais recommandé en prod)** : chiffrement + identité service-to-service.
  - En Kubernetes : via service mesh (Istio/Linkerd) ou mTLS applicatif.

Alternative (plus “zéro trust”) :
- **Token Exchange** (RFC 8693) : le gateway échange le token utilisateur contre un token interne dédié.

## 3) Protection au niveau API

- **Rate limiting / quotas** au gateway (anti-abus).
- **WAF** devant le gateway (en prod) pour protections L7.
- **CORS** strict (origins autorisées) pour le web.
- **Validation d’inputs** (Bean Validation) et limites (taille payload, timeouts).

## 4) Secrets, configuration, chiffrement

- Éviter les secrets en clair dans `config-repo/`.
- Stockage secrets :
  - **Kubernetes Secrets** + External Secrets (Azure Key Vault / HashiCorp Vault), ou
  - Spring Cloud Config + chiffrement (si conservé) + stockage Git privé.
- Limiter l’exposition :
  - Actuator sécurisé, endpoints minimaux exposés.

## 5) Observabilité et audit

- **Logs corrélés** : `traceId`/`spanId` (OpenTelemetry / Micrometer Tracing).
- **Audit** : journaliser événements métier (création bénéficiaire, virement) avec userId/claims.
- **Alerting** : erreurs 4xx/5xx, latences, taux de refus, tentatives d’accès.

## 6) IA / RAG (spécifique chatbot)

Risques : fuite de données, injection prompt, exfiltration.

Mesures :
- **Autorisation** : contrôler quels documents et quelles réponses un utilisateur peut obtenir.
- **Filtrage** : redaction PII/IBAN, politiques de confidentialité.
- **Traçabilité** : stocker sources, chunks utilisés, et décisions.
- **Isolation** : si modèle externe, contractualiser (DPA), chiffrer en transit, minimiser données envoyées.

## 7) Recommandation “POC réaliste”

- Démarrer avec : OIDC + JWT au gateway + RBAC basique + actuator protégé + secrets via variables d’env.
- Évoluer vers : mTLS/service mesh + Key Vault/Vault + WAF + politiques d’audit.
