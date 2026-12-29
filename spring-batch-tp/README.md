# TP Spring Batch 6 — transactions bancaires

Reprise de l'exemple YOUSSFI (Spring Boot 4 + Spring Batch 6).

## Lancer

```powershell
cd spring-batch-tp
..\mvnw.cmd spring-boot:run
```

- API : http://localhost:8077
- Swagger : http://localhost:8077/swagger-ui.html
- H2 : http://localhost:8077/h2-console (JDBC `jdbc:h2:mem:ebank_batch_db`)

Postgres optionnel :

```powershell
docker compose up -d
..\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Endpoints

| URL | Rôle |
|---|---|
| `GET /startJob` | Job CSV : lecture, validation, persistance, mise à jour des soldes |
| `GET /accounts` | Comptes après traitement |
| `GET /transactions` | Transactions importées |
| `GET /startSequentialJob` | Tasklets enchaînées `.start().next()` |
| `GET /startParallelJob` | Flows parallèles `.split()` |
| `GET /startComplexJob` | Logs → import CSV → stats parallèles → logs |

Relancer un job nécessite un nouveau paramètre `date` (déjà injecté à chaque appel).

Comptes de test : `A001` (12000) et `A002` (1000). Fichier `src/main/resources/transactions.csv`.
