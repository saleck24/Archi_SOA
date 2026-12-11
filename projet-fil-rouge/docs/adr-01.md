# ADR-01 : Architecture et choix technologiques – Phase 1 (S1)

## Contexte
Dans le cadre du sujet **S1 – Plateforme de demandes de bourses d'études**, trois administrations fictives doivent collaborer par API REST/JSON sans base de données partagée :
- **Ministère A (Enseignement supérieur)** : reçoit les demandes, vérifie l'éligibilité auprès de B, puis sollicite C si éligible.
- **Ministère B (Affaires sociales)** : référentiel d'éligibilité sociale en lecture seule.
- **Ministère C (Finances)** : enregistrement des engagements budgétaires simulés.

## Décision
1. **Hétérogénéité technologique (3 piles distinctes)** :
   - **Ministère A** : Java 17 / Jakarta REST (JAX-RS + Jersey/Grizzly), port `8080`, client `java.net.http.HttpClient` avec timeout explicite (3 s).
   - **Ministère B** : Python 3.11 (`http.server` standard), port `8081`.
   - **Ministère C** : Node.js 22 (`http` standard), port `8082`.
2. **Autonomie des données** : chaque SI possède son propre stockage en mémoire et n'accède jamais au stockage d'un autre SI.
3. **Préparation des phases suivantes** : séparation entre adaptateurs HTTP et logique métier, URLs de B et C configurables via variables d'environnement (`MINISTERE_B_URL`, `MINISTERE_C_URL`).

## Conséquences
- Aucune dépendance externe lourde pour B et C, démarrage immédiat et reproductible.
- Contrat OpenAPI 3.0.3 explicite aux frontières de chaque SI.
