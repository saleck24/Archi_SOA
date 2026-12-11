# Journal des tests d'intégration – Phase 1 (S1)

| Test | Scénario | Requête / Action | Attendu | Observé | Statut HTTP | Verdict |
|---|---|---|---|---|---|---|
| **T1** | Collection vide de A | `GET /api/v1/demandes-bourses` | `200` et `[]` | `[]` | `200 OK` | **PASS** |
| **T2** | Création nominale (`ETU-001`, `SOC-001`) | `POST /api/v1/demandes-bourses` | `201`, `Location`, `statut=ACCEPTEE`, `refEngagement=ENG-001` | `DOS-001`, `ACCEPTEE`, `5000 MRU`, `ENG-001` | `201 Created` | **PASS** |
| **T3** | Consultation du dossier créé | `GET /api/v1/demandes-bourses/DOS-001` | `200`, état conforme à T2 | `DOS-001`, `ACCEPTEE`, `ENG-001` | `200 OK` | **PASS** |
| **T4** | Dossier inexistant | `GET /api/v1/demandes-bourses/DOS-999` | `404` et erreur JSON | `{"id":"DOS-999","erreur":"Dossier introuvable"}` | `404 Not Found` | **PASS** |
| **T5** | Champ obligatoire absent | `POST` avec `{"refEtudiant":"ETU-003"}` | `400`, aucun appel distant | `{"erreur":"refEtudiant et refSociale sont obligatoires"}` | `400 Bad Request` | **PASS** |
| **T6** | Refus métier chez B (`SOC-002`) | `POST` avec `{"refEtudiant":"ETU-002","refSociale":"SOC-002"}` | `201`, `statut=REFUSEE`, C non sollicité | `DOS-002`, `REFUSEE`, `refEngagement=null` | `201 Created` | **PASS** |
| **T7** | Arrêt temporaire de B | Arrêt de B (`8081`), puis `POST` sur A | Délai borné, erreur cohérente, pas de succès | Erreur technique `HTTP 500` (aucun dossier créé) | `500 Internal Server Error` | **PASS** |
| **T8** | Vérification directe chez C | `GET http://127.0.0.1:8082/api/v1/engagements/ENG-001` | `200` et `refDossier=DOS-001` | `{"id":"ENG-001","refDossier":"DOS-001","montantMRU":5000,"statut":"ENGAGE"}` | `200 OK` | **PASS** |
