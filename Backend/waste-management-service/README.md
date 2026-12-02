# MS4 : Waste Management Service (moteur de décision de tri)

**Responsable :** Youssef Zawali · **Port :** 8084 · **Base :** PostgreSQL `waste_management_db` · **Nom Eureka :** `WASTE-MANAGEMENT-SERVICE`

Ce service répond à la question « **comment trier ?** ». Il indique au citoyen où jeter un objet précis, explique pourquoi, et estime l'impact écologique du recyclage. Il n'analyse pas d'image (rôle de MS6) et **n'appelle aucun autre microservice** : ce sont MS1, MS6 et le frontend qui l'interrogent.

## Architecture interne

```
controller/   API REST (6 contrôleurs, un par bloc fonctionnel)
service/      logique métier, transactions et cache
engine/       moteur de règles et normalisation de texte (Java pur, testé sans base)
entity/       6 entités JPA + recherches sans résultat
repository/   accès PostgreSQL (Spring Data JPA)
dto/          ce qui entre et sort de l'API (records Java)
exception/    erreurs 400 / 404 / 409 au format ProblemDetail
config/       cache Caffeine, audit, Swagger, données de démonstration
```

| Entité | Rôle |
|---|---|
| `WasteCategory` | Catégorie (PLASTIC, GLASS…) : code partagé avec les autres services, couleur du bac, recyclable, actif/inactif |
| `WasteItem` | Objet concret avec ses noms FR / AR / EN ; brouillon → publié → supprimé (logique) |
| `SortingRule` | Règle « SI conditions ALORS décision » d'un objet, avec une priorité |
| `SeparationGuideline` | Consignes d'une catégorie : préparation, accepté, refusé |
| `ValorisationInfo` | Ce que devient la catégorie après collecte, avec sa source |
| `ImpactFactor` | CO2 (kg), énergie (kWh) et eau (L) économisés par kg recyclé |
| `UnmatchedSearch` | Recherches sans résultat, pour compléter le référentiel |

Toutes les entités sauf `UnmatchedSearch` ont `createdAt`, `updatedAt` et `updatedBy` (remplis automatiquement par l'audit JPA).

## Le moteur de décision

Les règles d'un objet sont testées par **priorité croissante**. La première dont toutes les conditions correspondent aux réponses du citoyen est appliquée. Une règle sans condition (`{}`) correspond toujours : c'est la règle par défaut. Si aucune règle ne correspond, la catégorie décide : recyclable → `RECYCLER`, sinon `POUBELLE_ORDINAIRE`.

Exemple, la boîte de pizza :

| Priorité | Conditions | Décision | Explication |
|---|---|---|---|
| 1 | `{"clean": false}` | `POUBELLE_ORDINAIRE` | Un carton souillé par des graisses ne peut pas être recyclé |
| 2 | `{}` | `RECYCLER` | Une boîte propre et sèche se recycle avec les papiers et cartons |

Décisions possibles : `RECYCLER`, `POUBELLE_ORDINAIRE`, `DEPOT_DANGEREUX`, `CENTRE_UNIQUEMENT`.

## API

Toutes ces URL passent aussi par la Gateway : remplacer `localhost:8084` par `localhost:8090`.

| Méthode | URL | Usage |
|---|---|---|
| GET | `/api/waste-categories` | Catégories actives (`?activeOnly=false` pour toutes) |
| GET | `/api/waste-categories/{code}` | Détail d'une catégorie |
| GET | `/api/waste-categories/{code}/check` | **Pour MS1** : le code existe-t-il, est-il actif ? (jamais 404) |
| GET | `/api/waste-categories/{code}/guidance` | **Pour MS1 et MS6** : consignes + valorisation + impact d'une catégorie |
| POST / PUT | `/api/waste-categories`, `/{code}` | Créer (409 si doublon) / modifier |
| PATCH | `/api/waste-categories/{code}/deactivate` · `/activate` | Désactiver / réactiver |
| GET | `/api/items/search?q=boite pizza&lang=fr` | **Où jeter cet objet ?** Recherche FR / AR / EN (`lang` facultatif) |
| GET | `/api/items/unmatched-searches` | Recherches sans résultat (administration) |
| GET / POST / PUT / DELETE | `/api/items`, `/api/items/{id}` | Gérer les objets (créés en brouillon) |
| PATCH | `/api/items/{id}/publish` | Publier un objet |
| POST | `/api/sorting/evaluate` | **Décision de tri** pour un objet et les réponses du citoyen |
| GET / POST / PUT / DELETE | `/api/sorting/rules?itemId=`, `/api/sorting/rules/{id}` | Gérer les règles (409 si priorité déjà prise) |
| GET / POST / PUT / DELETE | `/api/guidelines?categoryCode=`, `/api/guidelines/{id}` | Consignes de séparation |
| GET / POST / PUT / DELETE | `/api/valorisation?categoryCode=`, `/api/valorisation/{id}` | Informations de valorisation |
| POST | `/api/impact/estimate` | Estimer l'impact d'une quantité recyclée |
| GET / POST / PUT / DELETE | `/api/impact/factors`, `/api/impact/factors/{categoryCode ou id}` | Facteurs d'impact |

Documentation interactive : **http://localhost:8084/swagger-ui.html**

## Exemples à tester dans Swagger

**Décision de tri** pour une boîte de pizza grasse (`POST /api/sorting/evaluate`) :

```json
{ "itemId": 1, "answers": { "clean": false } }
```

Réponse attendue : `"decision": "POUBELLE_ORDINAIRE"`. Avec `"clean": true` : `"RECYCLER"`. Sans réponse : `"RECYCLER"` et `"unansweredQuestions": ["clean"]`, que le frontend peut poser au citoyen.

**Impact** de 3 kg de plastique et 2 kg de verre (`POST /api/impact/estimate`) :

```json
{ "lines": [ { "categoryCode": "PLASTIC", "quantityKg": 3 }, { "categoryCode": "GLASS", "quantityKg": 2 } ] }
```

## Données de démonstration

Au premier démarrage, si la base est vide, `DataSeeder` ajoute 9 catégories, 12 objets avec leurs noms FR/AR/EN, leurs règles, des consignes, des informations de valorisation et 4 jeux de facteurs d'impact. Pour repartir de zéro, supprimez les tables de `waste_management_db` ou désactivez le remplissage avec `app.seed.enabled=false`.

⚠️ **Les facteurs d'impact de démonstration ne sont pas sourcés.** Avant la soutenance, remplacez-les par des facteurs issus d'une source publique (ADEME Base Empreinte, US EPA WARM…) et citez-la dans le champ `source`. Faites de même pour les `sourceReference` de la valorisation.

## Lancer le service

1. Le socle doit tourner : Docker (`postgres`), puis Eureka, puis Config Server (voir `Backend/README.md`).
2. Dans IntelliJ, lancez `WasteManagementServiceApplication`.
3. Vérifiez :
   - http://localhost:8761 affiche **WASTE-MANAGEMENT-SERVICE** en UP
   - http://localhost:8084/actuator/health affiche `"status": "UP"`
   - http://localhost:8090/api/waste-categories (via la Gateway) renvoie les 9 catégories

## Tests

```bash
mvn test
```

Les tests unitaires couvrent le moteur de règles, la normalisation du texte (accents français, lettres arabes) et le score de recherche. Ils ne nécessitent ni base de données ni Docker.

## Cache

Les catégories, les conseils d'une catégorie, le catalogue d'objets publiés, les règles d'un objet et les facteurs d'impact sont gardés en mémoire par Caffeine (500 entrées, 10 minutes). Chaque modification vide le cache concerné. L'état des caches est visible sur `/actuator/caches`.
