# Compte rendu – TP 2 : Contrats XML, SOAP et WSDL

## 1. Validation XML / XSD (Étape 1)

| Document | Bien formé ? | Valide (vs `effectifs-metier.xsd`) ? | Justification |
|---|---|---|---|
| **A.xml** | Oui | Oui | Balises correctement imbriquées et fermées ; ordre `<filiere>` puis `<annee>` respecté ; valeurs conformes aux motifs `[LM][1-3]-[A-Z]{2,6}` et `20[0-9]{2}-20[0-9]{2}`. |
| **B.xml** | Oui | Non | XML bien formé, mais `<xs:sequence>` impose `<filiere>` avant `<annee>` ; l'ordre inversé est rejeté par le XSD. |
| **C.xml** | Oui | Non | XML bien formé, mais `l3-info` en minuscules ne respecte pas le motif `[LM][1-3]-[A-Z]{2,6}`. |
| **D.xml** | Non | Non | Balise racine `<e:effectif>` non fermée : document mal formé, impossible à valider. |

---

## 2. Inspection du contrat WSDL et du XSD généré (Étape 3)

| Élément WSDL 1.1 | Question | Valeur effectivement observée (`docs/effectifs.wsdl` & `docs/effectifs.xsd`) |
|---|---|---|
| `types` | Types XSD et imports ? | Import de `http://127.0.0.1:8081/ws/effectifs?xsd=1` (`namespace="urn:universite:effectifs"`). Définit `effectif`, `effectifResponse`, `EffectifsFault` et `EffectifsFaultInfo`. |
| `message` | Entrée, sortie, faute ? | `effectif` (`tns:effectif`), `effectifResponse` (`tns:effectifResponse`), `EffectifsException` (`tns:EffectifsFault`). |
| `portType` | Interface et opération ? | `EffectifsPortType`, opération `effectif` avec `wsam:Action="urn:universite:effectifs:effectif"`. |
| `binding` | Version SOAP, style et usage ? | `EffectifsPortBinding` : `soap12:binding`, transport HTTP, style `document`, usage `literal`. |
| `service/port` | Nom et adresse concrète ? | Service `EffectifsService`, port `EffectifsPort`, adresse `http://127.0.0.1:8081/ws/effectifs`. |

**Comparaison avec `effectifs-metier.xsd` :** Le XSD généré par Metro utilise `xs:string` sans `xs:pattern` pour `filiere` et `annee` (la validation par regex est effectuée en Java dans `EffectifsService`), et ajoute les types de réponse (`effectifResponse`) et de faute (`EffectifsFaultInfo`).

---

## 3. Mesure du coût de représentation (Étape 4)

| Octets SOAP (`T1-response.xml`) | Octets JSON (`comparaison.json`) | Rapport SOAP / JSON |
|---|---|---|
| 232 octets | 22 octets | **10,55x** |

L'écart s'explique par l'enveloppe SOAP 1.2 (`Envelope`, `Body`), les déclarations d'espaces de noms (`xmlns:S`, `xmlns:ns2`) et les balises ouvrantes/fermantes XML. Cette mesure seule ne permet pas de conclure sur la latence ou la performance globale : la compression HTTP (gzip), la latence réseau, le coût de sérialisation/désérialisation et la mise en cache dominent souvent pour de petits messages.

---

## 4. Client Java généré (Étape 5)

- **Fichiers générés** dans `client/target/generated-sources/wsimport/mr/univ/soa/client/gen/` : `EffectifsService.java`, `EffectifsPortType.java`, `EffectifsException.java`, `EffectifsFaultInfo.java`, `Effectif.java`, `EffectifResponse.java`, `ObjectFactory.java`, `package-info.java`.
- **Proxy local vs réseau :** `EffectifsPortType` est une interface Java locale implémentée par un proxy dynamique (`jdk.proxy3.$Proxy52`) qui sérialise les appels en SOAP 1.2 sur HTTP.
- **Disponibilité :** Le contrat WSDL permet de générer le client hors ligne une fois récupéré, mais ne garantit pas la disponibilité du serveur à l'exécution.

---

## 5. Comparaison REST / OpenAPI (TP1) vs SOAP / WSDL (TP2)

| Critère | REST / OpenAPI (TP1) | SOAP / WSDL (TP2) |
|---|---|---|
| **Unité de conception** | Ressource (URI) | Opération / Service (`effectif`) |
| **Format / représentation** | JSON (léger) | XML / Enveloppe SOAP 1.2 |
| **Contrat et types** | OpenAPI (YAML/JSON) | WSDL 1.1 + XSD |
| **Méthodes / transport** | Verbes HTTP (`GET`, `POST`...) | `POST` HTTP (transport SOAP) |
| **Erreurs et données d'erreur** | Codes HTTP (`400`, `404`) + JSON | `SOAP Fault` (`Code`, `Reason`, `Detail`) |
| **Client et outillage** | `curl`, Postman, client HTTP | `wsimport`, proxy JAX-WS, SoapUI |
| **Cache HTTP usuel** | Oui (`GET` cacheable) | Non (`POST` non cacheable par défaut) |
| **Usages adaptés** | Portails Web, API publiques/mobiles | Intégrations institutionnelles, contrats stricts |

---

## 6. Réponses aux questions de synthèse

1. **REST vs SOAP :** REST est un *style architectural* adapté au portail Web ; SOAP est un *protocole* d'échange structuré adapté à l'exigence F6 du ministère (contrat formel WSDL/XSD).
2. **Code-first vs Contract-first :** En *code-first*, le WSDL est généré depuis le code Java ; en *contract-first*, on part du WSDL imposé par le ministère pour générer l'interface serveur, garantissant la stabilité du contrat.
3. **Isolation de l'adaptateur :** Isoler `EffectifsService` de `EffectifsDepot` découple le protocole SOAP du métier. Dans le TP1, il manque la filière et l'année universitaire pour calculer les effectifs réels.
4. **Idempotence et cache :** `effectif` est en lecture seule (sans effet de bord et idempotente), mais l'utilisation de HTTP `POST` en SOAP empêche la mise en cache HTTP standard.
5. **TLS vs WS-Security :** TLS chiffre le transport point-à-point ; WS-Security sécurise le message SOAP de bout en bout. Le header `correlationId` est purement informatif et n'active pas WS-Security.
6. **Tests de contrat :** Un WSDL publié décrit la syntaxe attendue mais ne prouve pas que tous les messages échangés ou cas d'erreur sont conformes ; d'où la nécessité des tests de contrat (T1–T7).
