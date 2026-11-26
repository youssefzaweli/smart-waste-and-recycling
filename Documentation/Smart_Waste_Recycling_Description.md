# Smart Waste & Recycling

*Ensemble pour une ville plus propre*

## Description détaillée du projet (version 6 microservices)

**Type de projet :** application de gestion intelligente des déchets, de collecte et de recyclage fondée sur une architecture microservices\
**Contexte :** projet académique -- module Architecture Web Distribuée (AWD)\
**Équipe :** 5 membres -- Ben Kacem Ayet, Zawali Youssef, Ben Nasr Emna, Esseket Ahmed, Rezgui Nawres\
**Durée indicative :** 5 semaines\
**Organisation :** 6 microservices = 5 microservices individuels (un par membre) + 1 microservice avancé commun aux cinq membres\
**Contraintes :** outils gratuits et open source ; prototype démontrable sans capteurs physiques ni partenariat réel avec une municipalité ou un centre de recyclage.

**Plan :** problématique → solution proposée → besoins fonctionnels → besoins non fonctionnels → diagramme d'architecture → microservices → conclusion.

------------------------------------------------------------------------

## 1. Présentation générale

Smart Waste & Recycling est une plateforme numérique qui facilite la gestion des déchets à l'échelle d'un quartier ou d'une ville. Elle permet au citoyen d'agir de quatre façons :

1.  **Signaler** un problème : dépôt sauvage, poubelle débordante, déchets encombrants.
2.  **Participer** à la propreté de son quartier par une **collecte volontaire** de déchets (ramassage organisé par le citoyen, seul ou en groupe).
3.  **Faire collecter ou déposer des produits recyclables** : plastique, papier et carton, verre, métal, textiles, petits appareils électroniques.
4.  **Se rassembler** : échanger avec les autres citoyens par messagerie et **organiser ou rejoindre des événements de collecte** (nettoyage d'un parc, d'une plage, d'un quartier).

Dans tous les cas, le citoyen **suit ses demandes** de bout en bout : statuts, notifications et historique d'activités.

La plateforme met en relation quatre catégories d'acteurs :

-   **Les citoyens**, qui signalent, déclarent des collectes volontaires, demandent la collecte de produits recyclables, communiquent entre eux et organisent ou rejoignent des événements.
-   **Les agents et administrateurs**, qui vérifient les demandes, gèrent les catégories, les objets et les règles de tri et suivent les opérations.
-   **Les collecteurs et équipes**, qui organisent les interventions et confirment les collectes.
-   **Les centres de collecte et de recyclage**, qui indiquent les types de déchets acceptés et les quantités réceptionnées.

Un service d'intelligence artificielle (vision par ordinateur) analyse les photos envoyées pour suggérer une catégorie de déchet (par exemple « Plastique (95 %) ») ou une situation (dépôt sauvage, poubelle débordante), puis oriente le citoyen vers les conseils de tri adaptés. Cette classification aide à orienter la demande mais ne remplace pas la validation humaine. Un service de gestion des déchets joue le rôle de **moteur de décision de tri** : il indique au citoyen où jeter un objet précis, explique pourquoi et estime l'impact écologique du recyclage.

L'objectif est de transformer un simple signalement ou une initiative citoyenne en action concrète : collecte, dépôt dans un point adapté ou orientation vers une filière de valorisation, avec une vraie dimension communautaire.

## 2. Problématique

Dans de nombreuses zones urbaines, quatre problèmes reviennent :

-   **Poubelles débordantes.**
-   **Tri insuffisant** : les déchets recyclables sont mélangés aux déchets ordinaires.
-   **Dépôts sauvages** : des déchets sont déposés dans des endroits inappropriés.
-   **Manque d'action coordonnée** : les citoyens, les agents, les collecteurs et les centres n'ont pas de cadre commun.

Le citoyen ne sait pas toujours à qui s'adresser, comment trier ni où déposer un objet précis. Les citoyens motivés qui nettoient spontanément un espace n'ont aucun cadre pour déclarer leur action, s'organiser avec d'autres volontaires ni faire évacuer les déchets ramassés. Les équipes de collecte manquent d'informations structurées sur la nature, la localisation et la quantité des déchets.

Une application limitée au signalement transmet une information sans garantir qu'une action suivra. Smart Waste & Recycling couvre une partie plus large du processus :

1.  Identifier et catégoriser les déchets ou le problème.
2.  Informer le citoyen sur le tri, avec une décision claire et expliquée pour un objet donné.
3.  Déterminer le mode de prise en charge adapté.
4.  Organiser une collecte, accueillir une collecte volontaire, un événement communautaire ou proposer un point de dépôt.
5.  Suivre l'opération jusqu'à sa confirmation.
6.  Enregistrer les quantités collectées, leur destination déclarée et leur impact estimé.

## 3. Solution proposée et objectifs

### Solution proposée

La plateforme propose quatre actions au citoyen :

-   **Signaler un problème.**
-   **Participer par une collecte volontaire.**
-   **Demander une collecte de produits recyclables.**
-   **Suivre ses demandes.**

À cela s'ajoute la dimension communautaire (messagerie et événements de collecte, parcours D).

### Objectif général

Développer une plateforme centralisée qui facilite le signalement des problèmes liés aux déchets, la participation citoyenne (collectes volontaires, événements, échanges), la collecte de produits recyclables et l'orientation des déchets vers des points de collecte ou des centres adaptés.

### Objectifs spécifiques

-   Permettre aux citoyens de signaler un dépôt sauvage, une **poubelle débordante** ou des déchets encombrants.
-   Permettre aux citoyens de déclarer une **collecte volontaire** de déchets (lieu, date, photos avant et après, quantité estimée) et d'organiser l'évacuation des déchets ramassés.
-   Permettre aux citoyens de demander la **collecte de produits recyclables** ou de trouver un point de dépôt.
-   Collecter des informations utiles : photo, localisation, catégorie, quantité approximative, description.
-   Utiliser un modèle d'IA pré-entraîné pour analyser les images et suggérer une catégorie ou une situation.
-   Indiquer au citoyen **où jeter un objet précis** (recherche multilingue FR / AR / EN), avec une décision de tri expliquée et les consignes de préparation.
-   Estimer l'**impact écologique** (CO₂, énergie, eau) des quantités recyclées.
-   Permettre aux citoyens de **communiquer** par messagerie (messages privés, groupes, discussions liées à un événement).
-   Permettre aux citoyens d'**organiser et de rejoindre des événements de collecte**, avec inscription, suivi de l'état et compte rendu.
-   Distinguer les demandes de nettoyage, de collecte volontaire et de collecte de produits recyclables.
-   Permettre aux collecteurs d'accepter, planifier et clôturer une opération.
-   Référencer des points de dépôt et des centres de recyclage selon les catégories acceptées.
-   Suivre les statuts des demandes et conserver l'historique des activités.
-   Produire des statistiques simples sur les déchets déclarés, les quantités collectées et les événements organisés.

## 4. Besoins fonctionnels

| Besoin | Description |
|---|---|
| Signalement | Déclarer une poubelle débordante, un dépôt sauvage, une accumulation ou des encombrants, avec photo, description et localisation. |
| Collecte recyclable | Demander la collecte de produits recyclables à domicile ou à un point de rendez-vous, ou être orienté vers un centre. |
| Collecte volontaire | Déclarer une action de nettoyage (photos avant/après, quantités) et organiser l'évacuation des déchets ramassés. |
| Notifications | Être informé dans l'application à chaque étape : nouveau message, inscription, changement d'état d'une demande ou d'un événement. |
| Statistiques | Tableau de bord : demandes, collectes, événements, répartition par catégorie, quantités, impact estimé. |
| Centres de recyclage | Référencer les centres, leurs catégories acceptées, les livraisons attendues et les quantités réceptionnées. |

## 5. Besoins non fonctionnels

| Besoin | Mise en œuvre |
|---|---|
| **Sécurité** (JWT, Keycloak) | Authentification et rôles délégués à Keycloak ; le JWT est vérifié à l'API Gateway ; fonctionnalités protégées selon le rôle. |
| **Performance** (réactivité) | Cache Caffeine pour les données très lues du moteur de tri ; échanges asynchrones via RabbitMQ pour ne pas bloquer l'utilisateur. |
| **Scalabilité** (microservices) | Services indépendants, déployables et dimensionnables séparément ; une base de données par service. |
| **Déploiement** (Docker) | Un conteneur par composant, orchestré avec Docker Compose. |

## 6. Périmètre fonctionnel

La plateforme comporte quatre parcours qui partagent les mêmes mécanismes de déclaration, de classification et de suivi.

### 6.1. Parcours A -- Signalement d'un problème (dont la poubelle débordante)

Exemples :

-   Poubelle publique débordante.
-   Dépôt sauvage de déchets dans la rue.
-   Accumulation de déchets sur un terrain ou un espace public.
-   Déchets encombrants abandonnés.

**Déroulement :**

1.  Le citoyen crée un signalement en choisissant le type : poubelle débordante, dépôt sauvage, accumulation, encombrants.
2.  Il ajoute une photo, une description et une localisation.
3.  Le service IA propose une catégorie ou une situation avec un niveau de confiance.
4.  Le signalement apparaît dans le tableau de bord de l'agent.
5.  L'agent vérifie, corrige si besoin, puis valide ou rejette.
6.  Une intervention est créée et affectée à un collecteur ou une équipe avec une date et un créneau.
7.  Le collecteur met à jour le statut de l'intervention.
8.  Le citoyen reçoit une notification à chaque étape jusqu'à la clôture.

### 6.2. Parcours B -- Collecte de produits recyclables

Catégories pouvant être prises en charge selon les capacités des centres référencés : plastique, papier et carton, verre, métal, vêtements et textiles, petits appareils électroniques (uniquement si un point de collecte approprié est référencé).

**Déroulement :**

1.  Le citoyen choisit « Demander une collecte de produits recyclables ».
2.  Il ajoute une photo, confirme le type de déchet, indique une quantité approximative et sa localisation.
3.  L'IA suggère une catégorie ; le citoyen peut la valider ou la corriger. La plateforme affiche les consignes de tri de la catégorie.
4.  La plateforme consulte les centres enregistrés et leurs catégories acceptées.
5.  Le citoyen choisit une collecte à domicile ou à un point de rendez-vous, ou un point de dépôt.
6.  Pour une collecte, un collecteur accepte la demande et confirme un créneau.
7.  Après la collecte ou le dépôt, l'opération est marquée réalisée et la quantité réceptionnée est enregistrée.
8.  Le citoyen reçoit une confirmation ; la quantité alimente les statistiques et l'estimation d'impact.

### 6.3. Parcours C -- Collecte volontaire de déchets

Ce parcours permet à un citoyen de nettoyer lui-même un espace (rue, plage, parc, terrain) et de faire reconnaître et évacuer son action.

**Déroulement :**

1.  Le citoyen déclare une collecte volontaire : lieu, date prévue, description, nombre approximatif de participants.
2.  Il ajoute une photo **avant** l'action.
3.  Après l'action, il ajoute une photo **après** et indique la quantité ramassée par catégorie.
4.  Le service IA analyse les photos (catégories visibles et comparaison avant/après, à titre indicatif).
5.  Un agent vérifie les informations et valide ou rejette la déclaration.
6.  Le citoyen choisit comment évacuer les déchets ramassés : **ramassage des sacs** par un collecteur à un point convenu, ou **dépôt dans un centre** adapté pour les déchets recyclables triés.
7.  L'évacuation est confirmée (collecte réalisée ou réception par le centre).
8.  L'action apparaît dans l'historique des activités du citoyen et dans les statistiques.

**Important :** la plateforme ne vérifie pas par elle-même qu'une collecte volontaire a eu lieu : la validation repose sur les photos et sur l'agent. La plateforme n'attribue ni récompense ni point dans ce prototype.

### 6.4. Parcours D -- Communauté : messagerie et événements de collecte

Ce parcours donne une dimension communautaire à l'application : les citoyens communiquent entre eux et s'organisent pour des actions collectives.

**A. Messagerie entre citoyens**

-   Envoyer et recevoir des messages privés.
-   Créer des conversations entre plusieurs citoyens (conversations de groupe).
-   Échanger des informations sur les collectes, les déchets et les points de collecte.
-   Discuter dans un espace de discussion associé à un événement.
-   Signaler ou bloquer un utilisateur en cas d'abus.

*Exemple :* une citoyenne a publié une demande de collecte de cartons. Un volontaire intéressé lui envoie un message pour demander la quantité approximative, confirmer l'adresse et convenir d'un horaire.

**B. Organisation d'événements de collecte**

-   Créer un événement de collecte ou de nettoyage : titre, description, date, heure, lieu.
-   Définir les types de déchets concernés (plastique, papier, verre...).
-   Fixer un nombre maximal de participants.
-   Consulter les événements à proximité.
-   S'inscrire ou annuler sa participation ; gérer la liste des participants.
-   Suivre l'état de l'événement : `PLANNED`, `FULL`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
-   Publier un bilan (compte rendu) après l'événement avec le nombre de participants et les quantités collectées.

**Déroulement (exemple « Clean-up Ariana ») :**

1.  Un volontaire crée l'événement « Clean-up Ariana » : samedi à 9 h, lieu, 15 participants souhaités, déchets plastiques.
2.  Les citoyens situés à proximité découvrent l'événement.
3.  Ils s'inscrivent et échangent dans le groupe de discussion de l'événement.
4.  Le jour prévu, ils participent à la collecte.
5.  À la fin, l'organisateur publie un bilan : nombre de participants et quantité collectée.

**Important :** la plateforme organise la mise en relation et le suivi. Elle ne réalise pas elle-même le recyclage et ne garantit pas la transformation des déchets. Le devenir des déchets est renseigné par le collecteur ou le centre de réception. Les quantités d'un compte rendu d'événement sont déclaratives.

## 7. Acteurs et rôles

| Acteur | Responsabilités |
|---|---|
| Citoyen | Créer un signalement (dont poubelle débordante), déclarer une collecte volontaire, demander une collecte de produits recyclables, rechercher où jeter un objet, consulter les consignes de tri et les centres, suivre ses demandes, échanger par messagerie, créer ou rejoindre un événement de collecte, consulter son historique d'activités. |
| Agent / administrateur | Vérifier et valider les demandes, gérer les catégories, les objets et les règles de tri, gérer les collecteurs et équipes, affecter les opérations, modérer les signalements d'abus, consulter le tableau de bord. |
| Collecteur | Consulter les opérations qui lui sont affectées, accepter ou refuser, confirmer un créneau, mettre à jour le statut, saisir la quantité collectée. |
| Responsable d'un centre | Gérer les informations du centre et les catégories acceptées, confirmer les quantités réceptionnées. |

Pour le prototype, un même compte de démonstration peut cumuler les rôles d'agent et de responsable de centre. Les rôles restent distincts dans la conception.

## 8. Fonctionnalités détaillées

### 8.1. Comptes et accès

-   Inscription et authentification, gestion des rôles (citoyen, agent, collecteur, responsable de centre).
-   Protection des fonctionnalités selon le rôle ; gestion du profil.
-   Authentification déléguée à Keycloak ; jeton JWT vérifié à l'API Gateway.

### 8.2. Signalements, collectes volontaires et demandes de collecte

-   Création d'un signalement, d'une déclaration de collecte volontaire ou d'une demande de collecte de produits recyclables.
-   Ajout de photos, description, localisation, quantité estimée.
-   Consultation de l'historique et suivi de l'état des demandes du citoyen.
-   Modification ou annulation tant que la demande n'est pas prise en charge.

### 8.3. Catégories, objets, règles de tri et impact (moteur de décision de tri)

-   Référentiel de catégories (plastique, verre, papier et carton, métal, textile, électronique, encombrants, déchets ordinaires...).
-   Référentiel d'**objets concrets** (boîte de pizza, pile, pot de yaourt...) avec leurs noms en français, arabe et anglais, pour une recherche multilingue.
-   **Moteur de règles** : une règle est un « SI condition ALORS décision » ; le moteur teste les règles par ordre de priorité et applique la première qui correspond (décisions : `RECYCLER`, `POUBELLE_ORDINAIRE`, `DEPOT_DANGEREUX`, `CENTRE_UNIQUEMENT`), avec une explication affichée au citoyen.
-   Consignes de séparation par catégorie (par exemple vider, aplatir, séparer).
-   Informations de valorisation par catégorie, rédigées par l'équipe à partir de sources publiques citées.
-   **Estimation d'impact écologique** : CO₂, énergie et eau économisés par kg recyclé, à partir de facteurs moyens issus de sources publiques. Ce sont des estimations.
-   Enregistrement des recherches sans résultat pour aider l'administrateur à compléter le référentiel.
-   Cache (Caffeine) des données très lues et rarement modifiées.

### 8.4. Analyse intelligente des images

-   Classification d'une photo par un modèle pré-entraîné exécuté localement.
-   Retour d'une catégorie suggérée, d'une situation (dépôt sauvage, poubelle débordante, aucune) et d'un score de confiance.
-   Indication des déchets potentiellement recyclables.
-   **Conseils de tri** : à partir de la catégorie reconnue, indication de la façon de trier et de l'endroit où déposer le déchet, en s'appuyant sur les règles du Waste Management Service.
-   Comparaison de photos avant et après pour une collecte volontaire, à titre indicatif.
-   Marquage « revue humaine recommandée » sous un seuil de confiance.
-   Conservation des résultats et mise à disposition des autres services.

Le résultat de l'IA est une **suggestion** que l'utilisateur peut valider ou corriger. Une photo peut être ambiguë, mal éclairée ou contenir plusieurs types de déchets. La validation humaine reste nécessaire dans les cas incertains. Le score n'est pas une probabilité calibrée.

### 8.5. Gestion des collectes et interventions

-   Gestion des collecteurs et des équipes.
-   Affectation d'une opération, date et créneau, acceptation ou refus.
-   Mise à jour des statuts, date réelle, quantité collectée, clôture.

Cycle de statuts d'une opération : `UNASSIGNED → ASSIGNED → ACCEPTED → SCHEDULED → IN_PROGRESS → COMPLETED` ; autres : `REFUSED` (retour à `UNASSIGNED`), `CANCELLED`.

Types d'opération : `CLEANUP` (nettoyage), `RECYCLABLE_COLLECTION` (produits recyclables), `VOLUNTEER_PICKUP` (ramassage des déchets d'une collecte volontaire).

Cycle d'une demande côté citoyen : `SUBMITTED → UNDER_REVIEW → ACCEPTED → SCHEDULED → IN_PROGRESS → COMPLETED` ; autres : `REJECTED`, `CANCELLED`. Dépôt dans un centre : `SUBMITTED → ORIENTED_TO_CENTER → DROPPED_OFF → RECEIVED`.

### 8.6. Centres de recyclage et points de dépôt

Chaque centre possède : nom, adresse, localisation, catégories acceptées, contact, horaires, statut actif ou inactif. Le prototype contient quelques centres fictifs, clairement identifiés comme données de démonstration.

### 8.7. Messagerie et événements de collecte

-   Messages privés et conversations de groupe entre citoyens.
-   Espace de discussion associé à un événement ou à une demande de collecte.
-   Signalement et blocage d'un utilisateur en cas d'abus.
-   Création, consultation (à proximité), inscription et annulation pour des événements de collecte.
-   Gestion du nombre maximal de participants et de l'état de l'événement.
-   Bilan après l'événement : participants et quantités collectées.
-   Notifications dans l'application (nouveau message, inscription, changement d'état d'un événement ou d'une demande).

L'envoi de SMS ou d'e-mails réels n'est pas obligatoire : les notifications peuvent être affichées dans l'application.

### 8.8. Tableau de bord et statistiques

Nombre de signalements (dont poubelles débordantes) ouverts et clôturés, de collectes volontaires déclarées et validées, de collectes de produits recyclables réalisées, d'événements de collecte organisés et de participants, répartition par catégorie, quantités estimées et réellement collectées ou réceptionnées, impact écologique estimé. Les quantités collectées ne sont pas des quantités recyclées : ce sont des quantités déclarées ou réceptionnées.

## 9. Architecture microservices

L'application suit une architecture de **six microservices** : cinq microservices individuels, un par membre, et un microservice avancé réalisé collectivement. Le frontend et les composants d'infrastructure ne comptent pas parmi les six.

### 9.1. Diagramme d'architecture

Déploiement : **Docker Compose, un conteneur par composant.**

```
                    Frontend (Angular)
                           │
                           ▼
      API Gateway (Spring Cloud Gateway · routage · vérification du JWT)  ◄──►  Keycloak
                           │                                              (authentification · rôles · JWT)
                           ▼
 ┌──────────────────────  6 Microservices  ────────────────────────┐
 │ MS1        MS2         MS3         MS4        MS5        MS6      │
 │ Waste      Collection  Recycling   Waste      Communi-   AI Waste │
 │ Reporting  Management  Center      Management cation &   Intelli- │
 │                                               Événements gence   │
 │ Java/      Java/       Java/       Java/      Java/      Python/  │
 │ Spring     Spring      Spring      Spring     Spring     FastAPI  │
 │ Boot       Boot        Boot        Boot       Boot       OpenCLIP │
 │ Spring     Spring      Spring      Spring     Spring     (vision) │
 │ Data JPA   Data JPA    Data JPA    Data JPA   Data Mongo          │
 │ PostgreSQL PostgreSQL  PostgreSQL  PostgreSQL MongoDB    PostgreSQL│
 └───────────────────────────────────────────────────────────────────┘
        │                      │                       │
     RabbitMQ            Eureka Server           Config Server
 (messaging asynchrone) (service discovery)  (configuration centralisée)
```

Synchrone : REST / OpenFeign via la Gateway · Asynchrone : RabbitMQ · Sécurité : Keycloak + JWT. Chaque microservice possède sa propre base de données (PostgreSQL ou MongoDB).

| N° | Microservice | Type | Responsable |
|---|---|---|---|
| 1 | Waste Reporting Service | Individuel | Membre 1 |
| 2 | Collection Management Service | Individuel | Membre 2 |
| 3 | Recycling Center Service | Individuel | Membre 3 |
| 4 | Waste Management Service (moteur de décision de tri) | Individuel | Membre 4 |
| 5 | Communication & Événements écologiques (Community Messaging & Events Service) | Individuel | Membre 5 |
| 6 | AI Waste Intelligence Service | Collectif, technologie avancée | Les cinq membres |

### 9.2. Les microservices individuels

#### Microservice 1 -- Waste Reporting Service (Membre 1)

**Responsabilité :** gérer les déclarations des citoyens : signalements, collectes volontaires, demandes de collecte de produits recyclables.

Fonctionnalités principales :

-   Déclarer une poubelle débordante, un dépôt sauvage, une accumulation ou des encombrants.
-   Déclarer une collecte volontaire : lieu, date, photos avant et après, quantités ramassées par catégorie, mode d'évacuation.
-   Demander la collecte de produits recyclables ou orienter vers un centre.
-   Ajouter photo, description, localisation ; consulter l'état des demandes.
-   Conserver la catégorie suggérée et la catégorie confirmée ; gérer le cycle de vie jusqu'à la validation.

Données principales :

-   `Report` : id, citizenId, reportType (OVERFLOWING_BIN, ILLEGAL_DUMP, WASTE_ACCUMULATION, BULKY_WASTE), description, location, imageReference, category, status, createdAt.
-   `CollectionRequest` : id, citizenId, wasteCategory, estimatedQuantity, unit, mode (HOME_COLLECTION, DROP_OFF), targetCenterId, location, imageReference, status, createdAt.
-   `VolunteerCollection` : id, citizenId, location, plannedDate, participantsCount, beforeImageReference, afterImageReference, quantities (catégorie, quantité, unité), evacuationMode (PICKUP, DROP_OFF), targetCenterId, status, createdAt.

Technologie : Java, Spring Boot, Spring Data JPA. Base de données : base dédiée (PostgreSQL).

#### Microservice 2 -- Collection Management Service (Membre 2)

**Responsabilité :** organiser les opérations de collecte et d'intervention (organisation et suivi).

Fonctionnalités principales :

-   Création des opérations de collecte.
-   Gérer les collecteurs et les équipes ; affecter les demandes validées aux collecteurs ou équipes.
-   Planifier dates et créneaux (un collecteur ne peut avoir deux opérations sur le même créneau).
-   Suivre l'avancement des opérations, mettre à jour les statuts, saisir la quantité collectée, confirmer la collecte et clôturer l'opération.
-   Traiter les trois types d'opération : nettoyage, collecte de produits recyclables, ramassage après collecte volontaire.

Données principales :

-   `CollectionOperation` : id, requestId, requestType, operationType, citizenId, wasteCategory, estimatedQuantity, location, collectorId, teamId, plannedDate, plannedTimeSlot, actualDate, collectedQuantity, unit, status.
-   `Collector` : id, keycloakUserId, name, contact, availability, status.
-   `Team` : id, name, members, status.

Technologie : Java, Spring Boot, Spring Data JPA. Base de données : base dédiée (PostgreSQL).

#### Microservice 3 -- Recycling Center Service (Membre 3)

**Responsabilité :** référencer les centres et points de collecte, leurs catégories acceptées et les quantités réceptionnées.

Fonctionnalités principales :

-   Gestion des centres : ajouter, modifier, désactiver un centre.
-   Catégories acceptées : définir les déchets acceptés par centre.
-   Recherche d'un centre selon le type de déchet (et la proximité).
-   Livraisons attendues : enregistrer les livraisons prévues.
-   Confirmation des réceptions : enregistrer les quantités réceptionnées ; conserver l'historique.

Données principales :

-   `RecyclingCenter` : id, name, address, latitude, longitude, contact, openingHours, active, managerId.
-   `AcceptedWasteCategory` : id, centerId, categoryCode.
-   `ExpectedDelivery` : id, centerId, requestId, citizenId, categoryCode, estimatedQuantity, unit, status.
-   `ReceivedWaste` : id, centerId, expectedDeliveryId, requestId, quantity, unit, receivedAt, validatedBy.

Technologie : Java, Spring Boot, Spring Data JPA. Base de données : base dédiée (PostgreSQL).

#### Microservice 4 -- Waste Management Service (Membre 4)

**Responsabilité :** passer d'un catalogue statique à un **moteur de décision de tri**. Le service aide le citoyen à savoir où jeter un objet précis, explique pourquoi, et estime l'impact écologique du recyclage. Il décrit **comment trier** ; il n'analyse pas d'image (rôle du microservice 6).

Six blocs fonctionnels et leurs entités :

1.  **Déchet** (`WasteItem`) : un objet concret (boîte de pizza, pile, pot de yaourt...) avec ses noms FR / AR / EN.
2.  **Catégories** (`WasteCategory`) : plastique, verre, papier et carton, métal, textile, électronique, encombrants.
3.  **Règles de tri** (`SortingRule`) : des règles par catégorie, classées par priorité.
4.  **Consignes** (`SeparationGuideline`) : préparation avant dépôt, ce qui est accepté ou refusé.
5.  **Valorisation** (`ValorisationInfo`) : informations de valorisation propres à chaque catégorie.
6.  **Facteur d'impact** (`ImpactFactor`) : facteurs de CO₂, énergie et eau économisés par kg recyclé.

Fonctionnalités principales :

-   Gérer les catégories et les objets concrets, et les rechercher en français, arabe et anglais (`GET /items/search`).
-   Gérer les règles de tri « SI condition ALORS décision » et les évaluer par ordre de priorité (`POST /sorting/evaluate`).
-   Définir les consignes de séparation (préparation avant dépôt, ce qui est accepté ou refusé).
-   Gérer les informations de valorisation par catégorie.
-   Estimer l'impact écologique d'une quantité recyclée (`POST /impact/estimate`).
-   Enregistrer les recherches sans résultat pour que l'administrateur complète le référentiel.
-   Mettre en cache (Caffeine) les données très lues, avec vidage du cache lors d'une modification.
-   Exposer le catalogue aux autres services et au frontend.

Données principales (6 entités) :

-   `WasteCategory` : id, code, name, binColor, status, createdAt, updatedAt, updatedBy.
-   `WasteItem` : id, categoryCode, nameFr, nameAr, nameEn, material, binType, status (BROUILLON, PUBLIÉ, supprimé logiquement), createdAt, updatedAt, updatedBy.
-   `SortingRule` : id, itemId, priority, conditions (JSON, par exemple `{"clean": false}`), decision (RECYCLER, POUBELLE_ORDINAIRE, DEPOT_DANGEREUX, CENTRE_UNIQUEMENT), explanation, createdAt, updatedAt, updatedBy.
-   `SeparationGuideline` : id, categoryCode, preparation, accepted, refused.
-   `ValorisationInfo` : id, categoryCode, process, result, sourceReference.
-   `ImpactFactor` : id, categoryCode, co2PerKg, energyPerKg, waterPerKg, source.

Traçabilité : les champs `createdAt`, `updatedAt` et `updatedBy` permettent de savoir qui a modifié quoi et quand.

Exemple de décision : le citoyen répond « ma boîte de pizza est grasse » ; le moteur teste la règle 1 (sale ?), elle correspond ; le service répond `POUBELLE_ORDINAIRE` avec l'explication « Un carton souillé par des graisses ne peut pas être recyclé ».

Les autres services ne conservent que le **code de catégorie** et ne copient pas ce référentiel. Les chiffres d'impact sont des **estimations** issues de sources publiques citées (par exemple ADEME ou EPA).

Technologie : Java, Spring Boot, Spring Data JPA, Caffeine. Base de données : base dédiée (PostgreSQL). Ce microservice n'a aucune dépendance vis-à-vis d'un autre : les autres services l'appellent seulement quand ils ont besoin d'une information.

#### Microservice 5 -- Communication & Événements écologiques (Membre 5)

*(Community Messaging & Events Service)*

**Responsabilité :** faire vivre la communauté des citoyens : messagerie entre citoyens et organisation d'événements de collecte. Le service produit aussi les notifications dans l'application et alimente l'historique d'activités (« Notification & User Activity »).

**Messagerie entre citoyens :**

-   Échanges autour des collectes et des événements.
-   Messages privés et conversations de groupe.
-   Espace de discussion associé à un événement ou à une demande de collecte.
-   Signalement et blocage des utilisateurs en cas d'abus.

**Organisation des événements de collecte :**

-   Création d'événements de collecte et de nettoyage (titre, description, date, heure, lieu, types de déchets, nombre maximal de participants).
-   Consultation des événements (à proximité) et inscription des volontaires ; annulation de participation.
-   Gestion des participants et suivi du statut de l'événement : `PLANNED`, `FULL`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
-   Publication d'un bilan : participants et quantité de déchets collectés.

**Notifications et activité :**

-   Notifications dans l'application (nouveau message, inscription, changement d'état).
-   Historique d'activités du citoyen.

Données principales :

-   `Conversation` : id, type (PRIVATE, GROUP, EVENT), eventId, createdAt.
-   `ConversationParticipant` : id, conversationId, userId, joinedAt.
-   `Message` : id, conversationId, senderId, content, sentAt, read.
-   `UserBlock` : id, blockerId, blockedUserId, createdAt.
-   `AbuseReport` : id, reporterId, reportedUserId, messageId, reason, status, createdAt.
-   `CollectionEvent` : id, organizerId, title, description, eventDate, location, wasteCategories, maxParticipants, status, createdAt.
-   `EventRegistration` : id, eventId, citizenId, status (REGISTERED, CANCELLED), registeredAt.
-   `EventSummary` : id, eventId, participantsCount, collectedQuantities (catégorie, quantité, unité), comment, publishedAt.
-   `Notification` : id, recipientId, title, message, type, relatedId, read, createdAt.

Technologie : Java, Spring Boot, Spring Data MongoDB. Base de données : base dédiée (MongoDB : documents autonomes, écritures fréquentes, lecture par conversation ou par utilisateur).

### 9.3. Microservice 6 -- AI Waste Intelligence Service (collectif, technologie avancée)

**Responsabilité :** analyser les photos de déchets par vision par ordinateur et mettre les résultats à disposition des cinq autres microservices. Ce service doit avoir une vraie fonctionnalité avancée, et pas seulement relayer un appel vers un modèle externe.

Quatre fonctionnalités principales :

1.  **Reconnaissance des déchets :** analyse la photo d'un déchet et identifie son type, par exemple « Plastique (95 %) », avec un niveau de confiance.
2.  **Catégorie suggérée :** propose automatiquement la bonne catégorie de déchet (code), que l'utilisateur peut valider ou corriger.
3.  **Détection de situations :** repère les situations à risque sur les photos des signalements : dépôt sauvage, poubelle débordante ou aucune situation.
4.  **Conseils de tri :** indique à l'utilisateur comment trier et où déposer le déchet, en s'appuyant sur les règles du Waste Management Service (MS4).

Fonctionnalités complémentaires :

-   Identification des déchets potentiellement recyclables.
-   Indicateur « revue humaine recommandée » sous un seuil configurable.
-   Comparaison avant/après pour une collecte volontaire (indicatif, jamais décisif).
-   Conservation des analyses et mise à disposition par identifiant.
-   Script d'évaluation sur un petit jeu d'images de test préparé par l'équipe.

**Frontière avec le microservice 4 :** le microservice 6 répond « de quelle catégorie s'agit-il ? » en retournant un code de catégorie. Le microservice 4 répond « comment la trier ? » à partir de ce code (règles, consignes, impact). Pour les conseils de tri, le microservice 6 **interroge** le microservice 4 avec le code de catégorie et relaie sa réponse. Aucune règle de tri n'est stockée dans le microservice 6.

Technologie : Python et FastAPI ; OpenCLIP ou un modèle de Hugging Face Transformers ; modèle pré-entraîné exécuté localement.

Données principales :

-   `ImageAnalysis` : id, requestId, requestType, imageReference, suggestedCategoryCode, situation, recyclable, confidenceScore, topK, needsHumanReview, modelName, analyzedAt.
-   `BeforeAfterComparison` : id, volunteerCollectionId, beforeAnalysisId, afterAnalysisId, indicator, analyzedAt.

Base de données : base dédiée (PostgreSQL).

**Limites :** le modèle doit être testé sur un petit ensemble d'images représentatives ; le score de similarité n'est pas une probabilité calibrée ; la comparaison avant/après est un indice qui aide l'agent, pas une preuve. Si le résultat est incertain, l'application demande une confirmation humaine.

**Organisation du travail collectif (indicative) :** préparation des images et tests ; intégration du modèle ; API et persistance ; module de comparaison avant/après ; intégration et tests avec les cinq autres services. Chaque membre garde la responsabilité de son microservice individuel ; la part de chacun dans le service collectif doit être consignée dans le dépôt (issues et commits) pour que les contributions restent vérifiables.

### 9.4. Composants d'infrastructure

-   **Frontend :** Angular.
-   **API Gateway (Spring Cloud Gateway) :** point d'entrée unique, routage et vérification du JWT.
-   **Keycloak :** authentification, rôles et émission des JWT ; dialogue avec la Gateway.
-   **Eureka Discovery Server :** découverte des services.
-   **Config Server :** configuration centralisée.
-   **Docker / Docker Compose :** un conteneur par composant ; **RabbitMQ** pour les échanges asynchrones.
-   **Bases de données :** une base indépendante par microservice.

Ces composants ne sont pas des microservices métier supplémentaires.

### 9.5. Communication entre les services

| De → vers | Mode | Échange | Si l'appelé est indisponible |
|---|---|---|---|
| MS1 → MS6 | Synchrone, OpenFeign | Analyse d'une photo : catégorie, situation, score | La demande est créée sans suggestion ; le citoyen choisit la catégorie |
| MS6 → MS4 | Synchrone, OpenFeign | Conseils de tri à partir du code de catégorie reconnu | Résultat d'analyse renvoyé sans conseils de tri |
| MS1 → MS4 | Synchrone, OpenFeign | Vérification du code de catégorie, consignes de tri | Liste de catégories mise en cache ; consignes non affichées |
| MS1 → MS2 | Synchrone, OpenFeign | Création d'une opération à la validation (nettoyage, collecte, ramassage volontaire) | Validation annulée, erreur 503, nouvel essai |
| MS1 → MS3 | Synchrone, OpenFeign | Livraison attendue pour un dépôt dans un centre | Orientation refusée ; la collecte reste possible |
| MS1, MS2, MS3, MS6 → MS5 | Asynchrone, RabbitMQ | Événements : demande créée, validée, opération planifiée, collecte réalisée, réception, analyse terminée (notifications dans l'application) | Messages conservés dans une file durable, traités au redémarrage |
| MS2, MS3 → MS1 | Asynchrone, RabbitMQ | Mise à jour du statut affiché au citoyen | File durable, rattrapage au redémarrage |
| Frontend → Gateway → MS3, MS4 | Synchrone, REST | Recherche de centres par catégorie ; catalogue, recherche d'objets, décision de tri, consignes, impact | Message d'erreur sur la page concernée |
| Frontend → Gateway → MS5 | Synchrone, REST (et temps réel si possible) | Messagerie, événements, inscriptions, bilans | Message d'erreur sur la page concernée |

Les résultats d'analyse du microservice 6 sont consultables par identifiant par les autres services qui en ont besoin ; MS1 est le principal consommateur.

**Règle d'architecture :** chaque microservice possède sa propre base de données. Aucun service n'accède directement aux tables d'un autre service. Les échanges se font par API ou par messages, avec des références par identifiant. L'asynchrone avec RabbitMQ peut être remplacé par des appels OpenFeign si l'équipe manque de temps.

## 10. Scénarios de démonstration

### Scénario 1 -- Collecte de produits recyclables (plastique)

1.  Un citoyen se connecte, crée une demande de collecte et ajoute une photo de bouteilles en plastique.
2.  Le microservice 6 suggère « Plastique » ; le citoyen confirme et indique 3 kg. Les consignes de tri du microservice 4 s'affichent.
3.  Le citoyen choisit la collecte ; un agent valide ; un collecteur est affecté et un créneau est fixé.
4.  Le collecteur confirme la récupération de 2,8 kg ; le citoyen est notifié ; le tableau de bord est mis à jour.
5.  Le microservice 4 estime l'impact : « Grâce à toi, X kg de CO₂ ont été évités » (estimation).

### Scénario 2 -- Signalement d'une poubelle débordante

1.  Un citoyen photographie une poubelle débordante et envoie le signalement avec sa localisation.
2.  L'IA suggère la situation « Poubelle débordante » ; un agent vérifie et valide.
3.  Une intervention de nettoyage est affectée à une équipe, réalisée et clôturée.
4.  Le citoyen reçoit les notifications et retrouve l'action dans son historique.

### Scénario 3 -- Signalement d'un dépôt sauvage

Même déroulement que le scénario 2, avec la catégorie « Dépôt sauvage ».

### Scénario 4 -- Collecte volontaire

1.  Un citoyen déclare une collecte volontaire dans un parc, avec une photo avant.
2.  Après l'action, il ajoute une photo après et indique les quantités ramassées par catégorie.
3.  Le microservice 6 analyse les photos et fournit un indicateur avant/après ; un agent valide la déclaration.
4.  Le citoyen demande le ramassage des sacs ; un collecteur effectue un ramassage (`VOLUNTEER_PICKUP`) et confirme la quantité.
5.  L'action apparaît dans l'historique des activités du citoyen.

### Scénario 5 -- Orientation vers un point de dépôt

1.  Un citoyen souhaite déposer du carton et choisit la catégorie « Papier et carton ».
2.  La plateforme affiche les centres qui acceptent cette catégorie ; le citoyen en choisit un.
3.  Après le dépôt, le responsable du centre confirme la quantité reçue.
4.  L'opération apparaît dans l'historique du citoyen et dans les statistiques.

### Scénario 6 -- Où jeter cet objet ? (moteur de décision de tri)

1.  Un citoyen tape « pizza » (ou « علبة بيتزا » en arabe) dans la barre de recherche ; le microservice 4 retrouve l'objet « Boîte de pizza ».
2.  Le citoyen répond « ma boîte est grasse » ; le moteur teste les règles par priorité.
3.  Le service répond `POUBELLE_ORDINAIRE` avec l'explication « Un carton souillé par des graisses ne peut pas être recyclé ».
4.  Si le citoyen cherche un objet inconnu (« stylo »), la recherche est enregistrée pour que l'administrateur ajoute l'objet.

### Scénario 7 -- Événement de collecte « Clean-up Ariana »

1.  Un volontaire crée l'événement « Clean-up Ariana » : samedi à 9 h, lieu, 15 participants, déchets plastiques.
2.  Les citoyens situés à proximité découvrent l'événement et s'inscrivent ; l'événement passe à `FULL` à 15 inscrits.
3.  Les participants échangent dans le groupe de discussion de l'événement.
4.  Le jour prévu, l'événement passe à `IN_PROGRESS` puis la collecte a lieu.
5.  L'organisateur publie le bilan : nombre de participants et quantité collectée ; l'événement passe à `COMPLETED`.

### Scénario 8 -- Messagerie entre citoyens

1.  Une citoyenne a publié une demande de collecte de cartons.
2.  Un volontaire intéressé lui envoie un message privé pour demander la quantité approximative, confirmer l'adresse et convenir d'un horaire.
3.  En cas de comportement abusif, l'un des deux peut signaler ou bloquer l'autre.

## 11. Technologies proposées

| Composant | Technologie |
|---|---|
| Frontend | Angular |
| Microservices 1 à 5 | Java, Spring Boot (Spring Data JPA pour MS1 à MS4, Spring Data MongoDB pour MS5) |
| Microservice 6 | Python, FastAPI |
| Modèle de vision | OpenCLIP ou Hugging Face Transformers |
| Cache (microservice 4) | Caffeine |
| Bases de données | PostgreSQL (une base par service) ; MongoDB pour le microservice 5 |
| API Gateway | Spring Cloud Gateway (routage, vérification du JWT) |
| Découverte | Netflix Eureka |
| Configuration | Spring Cloud Config |
| Authentification | Keycloak + JWT |
| Conteneurisation | Docker et Docker Compose (un conteneur par composant) |
| Communication synchrone | REST / OpenFeign (via la Gateway) |
| Communication asynchrone | RabbitMQ |
| Gestion du code | Git et GitHub |

Le choix définitif des versions et bibliothèques est fait au démarrage du développement, en privilégiant des versions compatibles et maintenues.

## 12. Périmètre du prototype et limites

### Inclus dans le prototype

-   Comptes et rôles.
-   Signalements (dont poubelle débordante), collectes volontaires et demandes de collecte de produits recyclables.
-   Photos et localisations.
-   Catalogue de catégories et d'objets, moteur de règles de tri, consignes et estimation d'impact.
-   Classification assistée par IA avec validation humaine.
-   Affectation, planification, confirmation d'une collecte ou d'une réception.
-   Référencement de centres et points de dépôt.
-   Messagerie entre citoyens et événements de collecte (inscription, état, bilan).
-   Notifications dans l'application et historique d'activités.
-   Tableau de bord avec quelques indicateurs.

### Hors périmètre

-   Capteurs IoT ou poubelles intelligentes.
-   Intégration avec les systèmes d'une municipalité ou d'organismes publics.
-   Paiement en ligne, récompenses ou points pour les collectes volontaires et les événements.
-   Optimisation avancée des tournées.
-   Application mobile native.
-   Vérification automatique de la qualité réelle du recyclage ou de la réalité d'une collecte volontaire ou d'un événement.
-   Modération automatique avancée des messages (la modération repose sur le signalement et sur l'agent).
-   Reconnaissance parfaite de tous les déchets.
-   Géolocalisation en temps réel des collecteurs.

### Hypothèses de démonstration

-   Collecteurs, équipes, centres et événements fictifs ; catégories acceptées configurées à la main.
-   Images de test issues d'un petit jeu public ou préparées par l'équipe.
-   Quantités saisies par le citoyen puis corrigées ou confirmées par le collecteur ou le centre.
-   Facteurs d'impact écologique indicatifs, issus de sources publiques citées.
-   Opérations simulées dans l'environnement de démonstration.

Il faut éviter de présenter des données fictives comme des données réelles.

## 13. Répartition du travail entre cinq membres

Équipe : Ben Kacem Ayet, Zawali Youssef, Ben Nasr Emna, Esseket Ahmed, Rezgui Nawres.

| Membre | Microservice individuel | Part dans le microservice 6 (indicative) |
|---|---|---|
| Membre 1 | Waste Reporting Service | Intégration avec les services consommateurs |
| Membre 2 | Collection Management Service | Module de comparaison avant/après |
| Membre 3 | Recycling Center Service | API et persistance |
| Membre 4 | Waste Management Service | Intégration du modèle et des prompts de classification ; conseils de tri (lien avec MS4) |
| Membre 5 | Communication & Événements écologiques | Préparation des images, jeu de test et script d'évaluation |

Travail commun : contrats API et modèles d'échange, dépôt Git et conventions, infrastructure, frontend et tableau de bord, tests d'intégration, documentation, démonstration et présentation.

## 14. Conclusion

**Smart Waste & Recycling** est une solution innovante, collaborative et durable pour une ville plus propre. La plateforme répond à un problème concret : poubelles débordantes, dépôts sauvages, tri insuffisant et manque de coordination. Elle met la technologie au service de la propreté urbaine et de la participation citoyenne.

Elle permet aux citoyens de devenir acteurs de la propreté de leur ville, en signalant, en collectant et en suivant leurs demandes. Un service d'analyse d'images par IA suggère une catégorie ou une situation ; un moteur de décision de tri indique où jeter un objet précis, explique pourquoi et estime l'impact écologique. Les citoyens communiquent par messagerie et organisent ou rejoignent des événements de collecte. Les agents valident, les collecteurs réalisent les opérations, les centres confirment les quantités reçues. Le système assure le suivi, les notifications, l'historique d'activités et des statistiques, au sein d'une architecture de six microservices indépendants : cinq individuels et un microservice d'intelligence artificielle réalisé collectivement. L'intelligence artificielle et un meilleur tri préservent l'environnement et construisent une ville plus verte.
