# Projet Fil Rouge – Phase 1 : Plateforme de demandes de bourses d'études (S1)

Interopérabilité REST/JSON entre trois ministères autonomes :
- **Ministère A (Enseignement supérieur)** : Java 17 / Jakarta REST (JAX-RS + Grizzly) — port `8080`
- **Ministère B (Affaires sociales)** : Python 3.11 (`http.server`) — port `8081`
- **Ministère C (Finances)** : Node.js 22 (`http`) — port `8082`

## Prérequis
- JDK 17+ et Maven 3.8.6+
- Python 3.11+
- Node.js 22+
- `curl` (intégré à Windows)

## Lancement (3 terminaux `cmd`)

1. **Terminal 1 – Ministère B (Python, port 8081) :**
   ```cmd
   python ministere-b\server.py
   ```
2. **Terminal 2 – Ministère C (Node.js, port 8082) :**
   ```cmd
   node ministere-c\server.js
   ```
3. **Terminal 3 – Ministère A (Java, port 8080) :**
   ```cmd
   mvn -f ministere-a\pom.xml clean package
   mvn -f ministere-a\pom.xml exec:java -Dexec.mainClass=mr.univ.soa.bourses.ServeurA
   ```

## Tests d'intégration complets T1–T8 (`cmd`)

- **T1 – Collection vide de A (`200`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" "http://127.0.0.1:8080/api/v1/demandes-bourses"
  ```
- **T2 – Création nominale A -> B -> C (`201`, `ACCEPTEE`, `ENG-001`) :**
  ```cmd
  curl --noproxy "*" -sS -i -H "Content-Type: application/json" -d "{\"refEtudiant\":\"ETU-001\",\"refSociale\":\"SOC-001\"}" "http://127.0.0.1:8080/api/v1/demandes-bourses"
  ```
- **T3 – Consultation du dossier créé (`200`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" "http://127.0.0.1:8080/api/v1/demandes-bourses/DOS-001"
  ```
- **T4 – Dossier inexistant (`404`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" "http://127.0.0.1:8080/api/v1/demandes-bourses/DOS-999"
  ```
- **T5 – Requête invalide, champ manquant (`400`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" -H "Content-Type: application/json" -d "{\"refEtudiant\":\"ETU-003\"}" "http://127.0.0.1:8080/api/v1/demandes-bourses"
  ```
- **T6 – Refus métier chez B (`201`, `REFUSEE`, C non sollicité) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" -H "Content-Type: application/json" -d "{\"refEtudiant\":\"ETU-002\",\"refSociale\":\"SOC-002\"}" "http://127.0.0.1:8080/api/v1/demandes-bourses"
  ```
- **T7 – Arrêt temporaire de B (fermer Terminal 1 puis exécuter, `502`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" -H "Content-Type: application/json" -d "{\"refEtudiant\":\"ETU-004\",\"refSociale\":\"SOC-001\"}" "http://127.0.0.1:8080/api/v1/demandes-bourses"
  ```
- **T8 – Vérification directe chez C (`200`, `ENG-001`) :**
  ```cmd
  curl --noproxy "*" -sS -w "\nHTTP %{http_code}\n" "http://127.0.0.1:8082/api/v1/engagements/ENG-001"
  ```
