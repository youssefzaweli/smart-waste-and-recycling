# Backend : infrastructure commune

Ce dossier contient le socle partagé par les six microservices :

| Composant | Dossier | Port | Rôle |
|---|---|---|---|
| Eureka | `discovery-server/` | 8761 | Registre : chaque service s'enregistre sous son nom logique |
| Config Server | `config-server/` | 8888 | Configuration centralisée (`config/application.properties` commun à tous) |
| API Gateway | `api-gateway/` | 8090 | Point d'entrée unique du frontend, routage `lb://NOM` et CORS |
| PostgreSQL | Docker | 5432 | Une base par service (créées par `docker/postgres/init-databases.sql`) |
| MongoDB | Docker | 27017 | Base de MS5 |
| RabbitMQ | Docker | 5672 / 15672 | Messages asynchrones (console : smartwaste / smartwaste) |
| Keycloak | Docker | 8180 | Authentification, rôles, JWT (console : admin / admin) |

Versions imposées par le module : **Java 17, Spring Boot 3.2.5, Spring Cloud 2023.0.4**. Ne pas mélanger d'autres versions.

## Conventions de l'équipe

| MS | `spring.application.name` | Port | Base | Préfixes routés par la Gateway |
|---|---|---|---|---|
| MS1 | `waste-reporting-service` | 8081 | `waste_reporting_db` | `/api/reports`, `/api/collection-requests`, `/api/volunteer-collections` |
| MS2 | `collection-management-service` | 8082 | `collection_management_db` | `/api/operations`, `/api/collectors`, `/api/teams` |
| MS3 | `recycling-center-service` | 8083 | `recycling_center_db` | `/api/centers`, `/api/deliveries` |
| MS4 | `waste-management-service` | 8084 | `waste_management_db` | `/api/waste-categories`, `/api/items`, `/api/sorting`, `/api/guidelines`, `/api/valorisation`, `/api/impact` |
| MS5 | `notification-activity-service` | 8085 | MongoDB `notification_db` | `/api/notifications`, `/api/activities`, `/api/conversations`, `/api/events` |
| MS6 | `ai-waste-intelligence-service` | 8086 | `ai_intelligence_db` | `/api/ai` |

Le nom Eureka est le `spring.application.name` en majuscules (ex. `WASTE-MANAGEMENT-SERVICE`) : c'est lui qu'on met dans `@FeignClient(name = ...)` et dans les routes de la Gateway. Un service qui ajoute un préfixe d'URL doit aussi l'ajouter dans `api-gateway/src/main/resources/application.yml`.

## Brancher un microservice Spring Boot sur le socle

Dépendances à ajouter dans le `pom.xml` du service (en plus de web, data-jpa, validation, le driver de base et springdoc) :

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-config</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

`application.properties` minimal (exemple MS4) :

```properties
spring.application.name=waste-management-service
server.port=8084
# Récupère les propriétés communes (Eureka, Actuator, RabbitMQ...) au Config Server.
# "optional:" : le service démarre quand même si le Config Server est éteint.
spring.config.import=optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}
# Filet de sécurité si le Config Server est éteint
eureka.client.service-url.defaultZone=${EUREKA_URL:http://localhost:8761/eureka/}

spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/waste_management_db
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

## Démarrage

```bash
cd Backend
docker compose up -d postgres mongodb rabbitmq keycloak   # 1. l'infrastructure
docker compose up -d --build discovery-server config-server api-gateway   # 2. Spring Cloud
# 3. lancer son microservice dans IntelliJ, puis vérifier qu'il apparaît sur http://localhost:8761
```

Ordre à respecter : Eureka, puis Config Server, puis les microservices, puis la Gateway. Un service peut mettre jusqu'à 30 s à apparaître dans Eureka, et la Gateway jusqu'à 30 s de plus avant de le joindre : un **503** pendant ce temps est normal.

On peut aussi lancer `discovery-server`, `config-server` et `api-gateway` dans IntelliJ au lieu de Docker : les valeurs par défaut pointent sur `localhost`.
