# MS6 : AI Waste Intelligence Service (service collectif, technologie avancée)

**Stack :** Python 3.11 à 3.14, FastAPI, OpenCLIP (exécuté localement), PostgreSQL `ai_intelligence_db` · **Port :** 8086 · **Nom Eureka :** `AI-WASTE-INTELLIGENCE-SERVICE`

Ce service analyse les photos de déchets. Il répond à « **de quelle catégorie s'agit-il ?** » : il renvoie un code de catégorie (le même que MS4), une situation (poubelle débordante, dépôt sauvage, aucune), si c'est recyclable, et un score. Pour savoir **comment trier**, il interroge MS4 et relaie sa réponse. Il ne stocke aucune règle de tri.

Le résultat est toujours une **suggestion** que l'utilisateur confirme ou corrige. Sous le seuil de confiance (0,6 par défaut), l'analyse est marquée `needsHumanReview`. Le score est une similarité, **pas une probabilité calibrée**.

## Comment fonctionne le modèle

CLIP est un modèle pré-entraîné qui compare une image à des phrases. On ne le réentraîne pas : on décrit chaque catégorie par quelques phrases (`app/classifier/prompts.py`), et la catégorie dont les phrases ressemblent le plus à l'image l'emporte. C'est la classification « zero-shot ». Pour améliorer les résultats, on ajuste les phrases, puis on mesure avec le script d'évaluation.

Le modèle tourne **sur la machine**, sans aucune API externe : les photos ne quittent jamais le serveur.

## Organisation du code (et parts de l'équipe)

| Dossier / fichier | Rôle | Part indicative (README du projet) |
|---|---|---|
| `app/classifier/` | Intégration du modèle OpenCLIP, prompts de classification, classifieur simulé | Youssef |
| `app/routers/`, `app/models.py`, `app/db.py`, `app/schemas.py` | API REST et persistance PostgreSQL | Nawres |
| `app/services/comparison_service.py` | Comparaison avant / après d'une collecte volontaire | Ahmed |
| `app/clients/ms4_client.py`, `app/messaging/publisher.py` | Intégration avec MS4 (Eureka) et MS5 (RabbitMQ) | Emna |
| `scripts/evaluate.py`, `dataset/` | Images de test et script d'évaluation | Ayet |
| `tests/` | Tests automatiques (11 tests) | Tous |

Chaque membre doit pouvoir expliquer sa partie à la soutenance : relisez-la et ouvrez une Issue GitHub pour chaque amélioration que vous y apportez.

## API

| Méthode | URL | Usage |
|---|---|---|
| POST | `/api/ai/analyze` | Analyser une photo (`file`, et `requestId`, `requestType` facultatifs, en multipart) |
| POST | `/api/ai/compare` | Comparer les photos `before` et `after` d'une collecte volontaire (`volunteerCollectionId` facultatif) |
| GET | `/api/ai/analyses/{id}` | Consulter une analyse |
| GET | `/api/ai/analyses?requestId=42` | Analyses d'une demande de MS1 |
| GET | `/api/ai/comparisons/{id}` | Consulter une comparaison |
| GET | `/api/ai/model` | Modèle utilisé, seuil, catégories et situations reconnues |
| GET | `/health`, `/info` | Observabilité (utilisés par Eureka) |

Swagger : **http://localhost:8086/docs** · Via la Gateway : `http://localhost:8090/api/ai/...`

### Exemple de réponse de `/api/ai/analyze`

```json
{
  "analysis": {
    "id": 1, "requestId": 42, "requestType": "COLLECTION_REQUEST",
    "imageReference": "3f2a...c9.jpg",
    "suggestedCategoryCode": "PLASTIC", "situation": "NONE", "recyclable": true,
    "confidenceScore": 0.87,
    "topK": [ {"categoryCode": "PLASTIC", "score": 0.87}, {"categoryCode": "GLASS", "score": 0.06}, {"categoryCode": "METAL", "score": 0.03} ],
    "needsHumanReview": false, "modelName": "open_clip:ViT-B-32/laion2b_s34b_b79k", "analyzedAt": "..."
  },
  "sortingGuidance": { "category": {...}, "guidelines": [...], "valorisation": [...], "impactFactor": {...} },
  "note": "Suggestion de l'IA, à confirmer ou corriger par l'utilisateur..."
}
```

`sortingGuidance` vient de MS4 (`GET /api/waste-categories/{code}/guidance`). Si MS4 est éteint, il vaut `null` et l'analyse reste valable.

## Communication avec les autres services

| Avec | Mode | Détail |
|---|---|---|
| MS1 → MS6 | Synchrone (REST) | MS1 envoie la photo à `POST /api/ai/analyze` avec son `requestId`. Côté Java, un `@FeignClient(name = "AI-WASTE-INTELLIGENCE-SERVICE")` en multipart, ou `RestClient` |
| MS6 → MS4 | Synchrone (REST via Eureka) | Conseils de tri de la catégorie reconnue ; repli sans conseils si MS4 ne répond pas en 2 s |
| MS6 → MS5 | Asynchrone (RabbitMQ) | Exchange topic `smartwaste.events`, clé `ai.analysis.completed`, publié quand un `requestId` est fourni. MS5 crée sa propre file liée à cette clé |

Événement publié :

```json
{ "eventId": "uuid", "eventType": "AiAnalysisCompleted", "occurredAt": "...", "source": "ai-waste-intelligence-service",
  "analysisId": 1, "requestId": 42, "requestType": "COLLECTION_REQUEST",
  "suggestedCategoryCode": "PLASTIC", "situation": "NONE", "confidenceScore": 0.87, "needsHumanReview": false }
```

## Lancer le service sur Windows (étape par étape)

1. Installez **Python 3.12 ou plus récent** depuis [python.org](https://www.python.org/downloads/). Pendant l'installation, cochez **« Add python.exe to PATH »**.
2. Ouvrez PowerShell dans le dossier `Backend\ai-waste-intelligence-service`.
3. Créez l'environnement virtuel (une seule fois) :
   ```
   python -m venv venv
   ```
4. Activez-le (à chaque nouvelle fenêtre PowerShell) :
   ```
   venv\Scripts\activate
   ```
   Si Windows refuse (« l'exécution de scripts est désactivée »), tapez une fois `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`, répondez `O`, puis recommencez.
5. Installez les dépendances (une seule fois, quelques minutes) :
   ```
   pip install -r requirements.txt -r requirements-ml.txt
   ```
6. Le socle doit tourner (Docker `postgres` et `rabbitmq`, Eureka). Lancez le service :
   ```
   uvicorn app.main:app --port 8086
   ```
   Au **premier** appel d'analyse, le modèle se télécharge (environ 600 Mo) : la première réponse peut prendre une à deux minutes, les suivantes moins d'une seconde.
7. Vérifiez :
   - http://localhost:8761 affiche **AI-WASTE-INTELLIGENCE-SERVICE** en UP
   - http://localhost:8086/docs : ouvrez `POST /api/ai/analyze`, **Try it out**, choisissez une photo, **Execute**

**Sans PyTorch** (PC peu puissant, ou pour développer le frontend) : sautez `requirements-ml.txt` et lancez avec le classifieur simulé :
```
$env:MODEL_BACKEND="mock"; uvicorn app.main:app --port 8086
```
Les réponses sont alors fausses mais au bon format. Ne l'utilisez jamais pour la démonstration.

## Tests et évaluation

```
pip install -r requirements-dev.txt
pytest
```

Les tests utilisent le classifieur simulé et une base SQLite temporaire : ni Docker, ni modèle, ni Eureka nécessaires.

Pour mesurer la qualité du vrai modèle, placez des photos dans `dataset/<CODE_CATEGORIE>/` (voir `dataset/README.md`) puis :
```
python -m scripts.evaluate
```
Le script affiche la précision globale et par catégorie, les confusions les plus fréquentes et la part d'images à revoir par un humain. Mettez ces chiffres dans la présentation : c'est la preuve que la technologie avancée a été évaluée, pas seulement branchée.

## Limites (à dire à la soutenance)

- Le modèle n'a pas été réentraîné : la qualité dépend des phrases de `prompts.py` et varie selon la lumière, l'angle et le nombre d'objets sur la photo.
- Le score est une similarité, pas une probabilité calibrée : d'où le seuil et la validation humaine.
- La comparaison avant / après est un indice (même lieu ? moins de déchets visibles ?), jamais une preuve qu'une collecte a eu lieu.
