# DevOps (POC)

## Docker Compose (backend)

Pré-requis : Docker Desktop.

Depuis la racine du repo :

- Build + run : `docker compose -f devops/docker-compose.yml up --build`
- Stop : `docker compose -f devops/docker-compose.yml down`

## URLs

- Eureka : http://localhost:8761
- Gateway : http://localhost:8080
- Swagger (via gateway) :
  - Bénéficiaires : http://localhost:8080/api/beneficiaires/swagger-ui.html
  - Virements : http://localhost:8080/api/virements/swagger-ui.html
  - Chat : http://localhost:8080/api/chat/swagger-ui.html

(Chaque service expose aussi son Swagger en direct si vous accédez au port du service : 8081/8082/8083.)

## Notes

- Le `config-service` monte le répertoire `config-repo/` local en lecture seule.
- Les routes Gateway sont définies dans `config-repo/gateway-service.yml` et utilisent `lb://...` => nécessite l’enregistrement dans Eureka.
