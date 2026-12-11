# Journal des tests – TP 2 SOAP et WSDL

## Tests SOAP 1.2 via curl (T1–T5)

| Test | Entrée / Requête | Résultat attendu | Résultat observé | Statut HTTP / Exception | Verdict | Justification |
|---|---|---|---|---|---|---|
| **T1** | `docs/requete-nominale.xml` (`L3-INFO`, `2026-2027`) | `nombreInscrits = 142` | `nombreInscrits = 142` (232 octets) | `HTTP 200 OK` | **PASS** | Cas nominal présent dans `EffectifsDepot`. |
| **T2** | `docs/T2-requete.xml` (`M1-IA`, `2026-2027`) | `nombreInscrits = 58` | `nombreInscrits = 58` | `HTTP 200 OK` | **PASS** | Cas nominal présent dans `EffectifsDepot`. |
| **T3** | `docs/T3-requete.xml` (`L3-CHIMIE`, `2026-2027`) | Faute typée `ERR-404` | Corps de réponse vide (`0` octet) | `HTTP 500 Internal Server Error` | **OBSERVÉ** | `EffectifsException("Effectifs non disponibles", "ERR-404")` levée côté serveur ; le serveur HTTP embarqué (`Endpoint.publish`) renvoie HTTP 500 sans corps SOAP Fault dans cet environnement. |
| **T4** | `docs/T4-requete.xml` (`L3-INFO`, `2026-2028`) | Faute typée `ERR-400` | Corps de réponse vide (`0` octet) | `HTTP 500 Internal Server Error` | **OBSERVÉ** | `EffectifsException("Annee incoherente", "ERR-400")` levée côté serveur (`fin != debut + 1`) ; HTTP 500 renvoyé sans corps SOAP Fault. |
| **T5** | `docs/T5-requete.xml` (balise `</s:Envelope>` manquante) | Rejet, pas de succès métier | `nombreInscrits = 142` | `HTTP 200 OK` | **OBSERVÉ** | Le parseur StAX/Woodstox lit `<s:Body><e:effectif>` en streaming et déclenche l'appel métier avant d'atteindre la fin de flux sans `</s:Envelope>`. |

## Tests client Java JAX-WS (T6–T7)

| Test | Appel | Résultat attendu | Résultat observé | Verdict | Justification |
|---|---|---|---|---|---|
| **T6** | `port.effectif("L3-INFO", "2026-2027")` | `T6 OK : 142` | `T6 OK : 142` | **PASS** | Invocation transparente via le proxy généré par `wsimport`. |
| **T7** | `port.effectif("L3-CHIMIE", "2026-2027")` | Faute typée `ERR-404` | `ClientTransportException: HTTP 500 : Internal Server Error` | **OBSERVÉ** | Le serveur renvoyant HTTP 500 avec un corps vide, le client Metro lève une `ClientTransportException` au lieu de désérialiser `EffectifsException`. |
