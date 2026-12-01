package tn.esprit.smartwaste.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Configuration centralisée.
 * Au démarrage, chaque microservice demande sa configuration au Config Server :
 *   - config/application.properties      : propriétés communes à tous les services
 *   - config/{spring.application.name}.properties : propriétés propres à un service
 * Mode "native" : les fichiers sont lus dans le classpath (pas de dépôt Git séparé).
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
