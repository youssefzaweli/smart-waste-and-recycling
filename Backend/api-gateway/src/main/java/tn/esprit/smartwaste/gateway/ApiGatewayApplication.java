package tn.esprit.smartwaste.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée unique (port 8090).
 * Les routes sont déclarées dans application.yml : "lb://NOM-DU-SERVICE" demande à Eureka
 * une instance disponible du service, puis la Gateway lui transmet la requête (load balancing).
 * La vérification du JWT Keycloak sera ajoutée à l'étape sécurité.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
