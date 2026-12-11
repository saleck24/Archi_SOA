# TP 2 – Contrats XML, SOAP et WSDL (`soa-tp2-soap`)

Prototype local de service SOAP 1.2 (JAX-WS / Eclipse Metro 4.0.2) pour la consultation des effectifs par le ministère.

## Prérequis

- **JDK** : 17 ou 21 (cible de compilation : Java 17)
- **Maven** : 3.8.6+ (testé avec 3.9.10)
- **curl** : pour l'inspection WSDL/XSD et les tests SOAP 1.2

## Structure du projet

- `pom.xml` : projet Maven du serveur (`mr.univ.soa:soa-tp2-soap`)
- `src/main/java/mr/univ/soa/soap/` : `EffectifsDepot`, `EffectifsFaultInfo`, `EffectifsException`, `EffectifsService`, `Serveur`
- `client/` : module Maven indépendant (`mr.univ.soa:soa-tp2-client`) avec `wsimport` et `ClientMinistere`
- `docs/` : schéma XSD pédagogique, exemples XML A–D, WSDL/XSD générés, requêtes/réponses T1–T5, `tests.md` et `compte-rendu-tp2.md`

## Procédure de reproduction (2 terminaux `cmd`)

### Terminal A : Démarrer le serveur SOAP

```cmd
mvn clean package
mvn exec:java -Dexec.mainClass=mr.univ.soa.soap.Serveur
```

Le serveur publie le contrat à l'adresse : `http://127.0.0.1:8081/ws/effectifs?wsdl`

### Terminal B : Inspecter, tester et exécuter le client

1. **Télécharger le WSDL et le XSD :**
   ```cmd
   curl --noproxy "*" -fsS "http://127.0.0.1:8081/ws/effectifs?wsdl" -o docs/effectifs.wsdl
   curl --noproxy "*" -fsS "http://127.0.0.1:8081/ws/effectifs?xsd=1" -o docs/effectifs.xsd
   ```

2. **Exécuter une requête SOAP 1.2 (T1) :**
   ```cmd
   curl --noproxy "*" -sS -D docs/T1-headers.txt -o docs/T1-response.xml -w "HTTP %{http_code}\n" -H "Content-Type: application/soap+xml; charset=utf-8; action=\"urn:universite:effectifs:effectif\"" --data-binary "@docs/requete-nominale.xml" "http://127.0.0.1:8081/ws/effectifs"
   ```

3. **Générer et exécuter le client Java (T6–T7) :**
   ```cmd
   mvn -f client/pom.xml clean generate-sources
   mvn -f client/pom.xml compile exec:java -Dexec.mainClass=mr.univ.soa.client.ClientMinistere
   ```
