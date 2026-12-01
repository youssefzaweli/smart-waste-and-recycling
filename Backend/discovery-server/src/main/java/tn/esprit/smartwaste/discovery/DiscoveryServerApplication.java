package tn.esprit.smartwaste.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Registre des services (Eureka).
 * Chaque microservice s'y enregistre sous son nom logique (ex. WASTE-MANAGEMENT-SERVICE)
 * et envoie un heartbeat toutes les 30 s. Eureka est un registre, pas un proxy :
 * aucune requête métier ne passe par lui.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
