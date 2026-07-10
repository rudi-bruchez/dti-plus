# Conception — DTI Plus (validateur XML DEB/EMEBI en CLI Java)

## Contexte

Le dépôt ne contient qu'une amorce de spec (`specs/START.md`, 8 lignes) et le manuel
officiel `docs/DEB _Manuel_mode_DTI+_Xml_v1.3.8.pdf` (en réalité v1.3.9, DGDDI, DEBWEB2022).
Le besoin : une application **CLI Java** qui reçoit un fichier XML au format **DTI+**
(réponse à l'EMEBI et/ou état récapitulatif TVA), le valide, et écrit sur STDOUT soit
`OK`, soit la liste des non-conformités.

**Constat structurant de l'analyse du manuel** : le XSD fourni au §3.5 est volontairement
permissif (presque tout est `xsd:string`/`xsd:integer`). Il ne couvre que la structure
(arbre `INSTAT > Envelope > Declaration > Item`, cardinalités, ordre). **L'essentiel de la
valeur de validation est dans les « contrôles » du §3.3.3** — formats, énumérations,
longueurs, bornes numériques et règles métier — qui doivent être codés au-delà du XSD.

## Décisions validées avec l'utilisateur

1. **Périmètre** : XSD (structure) + **tous** les contrôles §3.3.3, y compris la validité
   de la nomenclature CN8.
2. **Sortie** : texte lisible, un constat par ligne ; `OK` si aucun blocage ; code de
   sortie ≠ 0 si au moins une erreur.
3. **Entrée** : chemin de fichier passé en argument.
4. **Build** : Maven, Java 21, fat-jar exécutable (maven-shade). JAXP du JDK pour XML/XSD
   → **aucune dépendance runtime**. JUnit 5 en test uniquement.
5. **Nomenclature CN8** : liste officielle embarquée dans `src/main/resources`.
6. **Gravité** : deux niveaux — **erreurs** (bloquantes, exit ≠ 0) et **avertissements**
   (affichés, non bloquants).

## Architecture

Pipeline en étapes, chaque unité a une responsabilité unique et testable isolément :

```
Main → XmlLoader → SchemaValidator → InstatMapper → Validator(rules) → ReportPrinter
                        (XSD)          (DOM→modèle)     (contrôles §3.3.3)
```

1. **`Main` (cli)** — lit l'argument chemin, orchestre, choisit le code de sortie.
2. **`XmlLoader`** — parse le fichier en DOM (JAXP, sécurisé : XXE désactivé). Un fichier
   non bien formé ⇒ erreur de parsing (avec position) et arrêt.
3. **`SchemaValidator`** — valide le DOM contre le XSD embarqué (`instat.xsd`, repris du
   §3.5). Possède la **présence/cardinalité/ordre** des balises. Retourne les erreurs
   structurelles.
4. **`InstatMapper`** — mappe le DOM vers un modèle de `record` immuables
   (`Instat, Envelope, Party, DateTimeInfo, Declaration, Item, Cn8, NatureOfTransaction`).
   Rend les contrôles sémantiques lisibles et unitairement testables.
5. **`Validator` + règles** — applique les contrôles §3.3.3 sur le modèle. Chaque règle
   produit des `Finding(severity, path, message)`. Les règles sont **null-safe** : la
   présence des balises obligatoires est déjà couverte par le XSD, donc une balise absente
   est ignorée par la couche sémantique (pas de doublon d'erreur).
6. **Référentiels** :
   - `NomenclatureRepository` — charge les codes CN8 embarqués dans un `Set<String>`.
   - `CountryCodes` — codes ISO 3166-1 alpha-2 via `Locale.getISOCountries()` du JDK
     (aucun fichier externe requis).
   - `VatKey` — validation de la clé du n° TVA français : `clé == (12 + 3×(SIREN mod 97)) mod 97`.
7. **`ReportPrinter`** — met en forme les findings sur STDOUT et calcule l'issue.

### Flux de données et gestion des cas
- XSD d'abord ; les erreurs structurelles sont collectées mais **n'empêchent pas** la
  passe sémantique (règles null-safe) → un maximum de constats en une seule exécution.
- Sortie :
  - 0 erreur, 0 avertissement → `OK` (exit 0)
  - 0 erreur, N avertissements → lignes `AVERTISSEMENT ...` puis `OK` (exit 0)
  - ≥1 erreur → lignes `ERREUR ...` (+ avertissements), **pas** de `OK` (exit 1)
- **Codes de sortie** : `0` valide · `1` non conforme / XML mal formé · `2` fichier
  introuvable ou illisible · `3` erreur interne (ressource embarquée manquante).
- Format d'une ligne : `ERREUR   <chemin/balise> : <message>` (ex.
  `ERREUR   Envelope/envelopeId : longueur 5 > 4 caractères maximum`).

## Tableau des contrôles (§3.3.3) à implémenter

| Balise | Oblig. | Contrôle |
|---|---|---|
| `envelopeId` | oui | ≤ 4 alphanumériques |
| `DateTime/date` | oui | format `20AA-MM-JJ`, date calendaire valide (AA 01-99, MM 01-12, JJ 01-31) |
| `DateTime/time` | non | format `HH:MM:SS` |
| `Party@partyType` | oui | ∈ {PSI, TDP} |
| `Party@partyRole` | oui | ∈ {sender, PSI} |
| `partyId` | oui | 18 car. `FR`+2AN+9N+5N ; clé TVA valide ; 5 derniers à blanc → **avertissement** |
| `partyName` | oui | ≤ 14 alphanumériques |
| `softwareUsed` | non | ≤ 14 alphanumériques |
| `declarationId` | oui | 6 numériques ; **unique par `referencePeriod`** (règle croisée) |
| `referencePeriod` | oui | format `20AA-MM` |
| `PSIId` | oui | même format que `partyId` ; clé TVA valide |
| `functionCode` | oui | = `O` |
| `declarationTypeCode` | oui | ∈ {1, 4, 5} |
| `flowCode` | oui | ∈ {A, D} |
| `currencyCode` | oui | = `EUR` |
| `itemNumber` | oui | entier ≥ 1, ≤ 6 chiffres |
| `CN8/CN8Code` | non | 8 caractères **présents dans la nomenclature** embarquée |
| `CN8/SUCode` | non | libre |
| `CN8/additionalGoodsCode` | non | 9ᵉ caractère nomenclature |
| `MSConsDestCode` | non | code pays ISO valide |
| `countryOfOriginCode` | non | code pays ISO valide ; absent à l'expédition (`flowCode=D`) → **avertissement** |
| `netMass` | non | entier ≥ 0, ≤ 10 chiffres (max 9999999999) |
| `quantityInSU` | non | entier > 0, ≤ 10 chiffres |
| `invoicedAmount` | oui | entier > 0, ≤ 11 chiffres (max 99999999999) |
| `partnerId` | non | code pays ISO + identifiant TVA (2 lettres + alphanumériques) |
| `invoicedNumber` | non | ≤ 8 alphanumériques |
| `statisticalProcedureCode` | oui | numérique (pas d'énumération dans le manuel) |
| `natureOfTransactionACode` | oui* | ∈ {1..9}, 1 chiffre (*si `NatureOfTransaction` présent) |
| `natureOfTransactionBCode` | non | ∈ {0,1,2,3,4,9}, 1 chiffre |
| `modeOfTransportCode` | non | ∈ {1,2,3,4,5,7,8,9}, 1 chiffre |
| `regionCode` | non | 2 chiffres 01-99 ; `2A`/`2B` (Corse) acceptés → **avertissement** « re-codé en 20 » |

## Arborescence projet

```
pom.xml
src/main/java/com/babaluga/dtiplus/
  Main.java
  cli/Cli.java
  xml/{XmlLoader,SchemaValidator,InstatMapper}.java
  model/{Instat,Envelope,Party,DateTimeInfo,Declaration,Item,Cn8,NatureOfTransaction}.java
  validation/{Validator,Finding,Severity,Rule}.java  +  validation/rules/*.java
  reference/{NomenclatureRepository,CountryCodes,VatKey}.java
  report/ReportPrinter.java
src/main/resources/
  instat.xsd
  cn8/cn8-codes.txt        (un code par ligne)
  cn8/README.md            (source + procédure de mise à jour annuelle)
src/test/java/...          (JUnit 5, un test par règle + tests d'intégration)
src/test/resources/
  valide.xml               (exemple §3.4 du manuel — valide avec avertissements)
  invalide-*.xml           (fixtures : date, énumérations, longueurs, clé TVA, CN8, doublon)
```

Package racine `com.babaluga.dtiplus`. Analyse d'arguments en Java pur (une commande, un
argument) — pas de dépendance CLI supplémentaire. Invocation :
`java -jar dti-plus.jar <fichier.xml>`.

## Point ouvert à traiter pendant l'implémentation

**Données CN8 absentes du dépôt.** La liste officielle (~9600 codes, mise à jour annuelle,
source Eurostat RAMON / douane) doit être sourcée. Livraison :
- `cn8-codes.txt` embarqué + `README.md` documentant la source et la procédure de mise à jour.
- **Comportement de repli** : si la liste embarquée est vide/placeholder, `CN8Code` émet un
  **avertissement** « nomenclature non vérifiée (référentiel absent) » plutôt qu'une erreur,
  afin que l'app reste fonctionnelle avant que le fichier soit renseigné. Une fois le fichier
  fourni, le contrôle devient une erreur bloquante en cas de code inconnu.

## Tests / vérification de bout en bout

1. **Tests unitaires** (JUnit 5) : une classe par règle (valeurs valides, bornes,
   invalides) ; `VatKey` (clé correcte/incorrecte) ; formats date/période.
2. **Tests d'intégration** :
   - `valide.xml` (exemple §3.4) ⇒ `OK` (exit 0) avec avertissements attendus (Corse `2A`,
     `partnerId` étranger, origine).
   - `invalide-*.xml` ⇒ constats d'erreur ciblés et exit 1.
   - fichier mal formé ⇒ exit 1 ; chemin inexistant ⇒ exit 2.
3. **Vérification manuelle** après build :
   `mvn -q package && java -jar target/dti-plus.jar src/test/resources/valide.xml`
   → doit afficher les avertissements puis `OK`.

## Après approbation

Le document de conception sera écrit dans `specs/` (préférence de l'utilisateur, dossier
existant) sous `specs/YYYY-MM-DD-dti-plus-design.md` et commité, avant de démarrer
l'implémentation Maven.
