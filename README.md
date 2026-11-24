# Projet JEE — Architectures Microservices (YOUSSFI)

Workspace regroupant le **projet de synthèse** (EBank) et l’**Activité Pratique N°1**.

## 1. Projet synthèse — EBank MS App

Vidéos : [Part 1](https://www.youtube.com/watch?v=cdFz3VemT1Q) · [Part 2](https://www.youtube.com/watch?v=JHvxSZTWSsY) · [Part 3](https://youtu.be/wDheR7_2jkQ)

| Service | Port | Rôle |
|---------|------|------|
| discovery-service | 8761 | Eureka |
| customer-service | 8056 | Clients + MCP |
| ebank-service | 8057 | Comptes + Feign + Circuit Breaker + MCP |
| gateway-service | 9999 | Gateway dynamique + CORS |
| ebank-bot | 8058 | Spring AI + MCP + REST (+ Discord/Telegram optionnels) |
| angular-front | 4200 | Comptes + Assistant IA (streaming) |

### Démarrage

```powershell
cd c:\Users\anasl\Desktop\projet_jee_2

# Ordre recommandé (5 terminaux) :
.\mvnw.cmd -pl discovery-service spring-boot:run
.\mvnw.cmd -pl customer-service spring-boot:run
.\mvnw.cmd -pl ebank-service spring-boot:run
.\mvnw.cmd -pl gateway-service spring-boot:run
.\mvnw.cmd -pl ebank-bot spring-boot:run

cd angular-front
npm start
```

Clé OpenAI : fichier gitignoré `ebank-bot/src/main/resources/application-local.properties`  
(ou `$env:OPENAI_API_KEY="sk-..."`).

Discord / Telegram (optionnel) dans le même fichier :
```properties
discord.token=...
telegram.token=...
telegram.bot.username=EbankBot
```

### Tests

- Eureka : http://localhost:8761
- Clients : http://localhost:9999/customer-service/customers
- Comptes : http://localhost:9999/ebank-service/accounts
- Chat : http://localhost:9999/ebank-bot/chat?query=liste%20des%20clients
- Angular : http://localhost:4200

---

## 2. Activité Pratique N°1 — bank-account-service

Vidéo : [Implémentation d'un micro-service](https://www.youtube.com/watch?v=2-qloZcvhAw) · GraphQL : [FsdR09jlqaE](https://www.youtube.com/watch?v=FsdR09jlqaE)

Couvre : Web, JPA, H2, Lombok, entité `Compte`, repository, REST, Swagger, Spring Data REST + projection, DTO/Mapper, Service, GraphQL.

```powershell
.\mvnw.cmd -pl bank-account-service spring-boot:run
```

- REST : http://localhost:8081/comptes
- Spring Data REST : http://localhost:8081/api/comptes
- Projection : http://localhost:8081/api/comptes?projection=p1
- Swagger : http://localhost:8081/swagger-ui/index.html
- GraphiQL : http://localhost:8081/graphiql

---

## Autres TPs Classroom (hors ce workspace pour l’instant)

| Activité | Sujet |
|----------|--------|
| N°2 | Facturation (customer/inventory/billing + config) — [GitHub](https://github.com/mohamedYoussfi/micro-services-app) |
| Angular | Gestion produits Angular 19 |
| N°4 | Kafka + Spring Cloud Stream |
