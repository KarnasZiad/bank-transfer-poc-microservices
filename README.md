# Bank POC — Microservices (Spring Boot / Spring Cloud)

Ce repo contient un POC de gestion de bénéficiaires et virements (web + mobile) en micro-services.

## Modules
- `config-service` : Spring Cloud Config Server (backend *native* via dossier `config-repo/`)
- `discovery-service` : Eureka Server
- `gateway-service` : Spring Cloud Gateway
- `beneficiary-service` : CRUD Bénéficiaires + OpenAPI
- `virement-service` : CRUD Virements + OpenAPI (référence bénéficiaireId)
- `chat-bot-service` : Chatbot (squelette RAG basé PDF)

## Démarrage (local)
1. Lancer `config-service` puis `discovery-service` puis `gateway-service`.
2. Lancer `beneficiary-service` et `virement-service`.

Commandes (depuis la racine):
- `mvn -q -DskipTests package`
- `mvn -pl config-service spring-boot:run`

## Démarrage (Docker Compose)

Voir `devops/README.md`.
