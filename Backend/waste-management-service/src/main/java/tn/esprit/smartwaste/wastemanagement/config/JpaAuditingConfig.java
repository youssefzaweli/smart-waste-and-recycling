package tn.esprit.smartwaste.wastemanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Active le remplissage automatique de createdAt / updatedAt / updatedBy.
 * Pour l'instant "updatedBy" vaut "system" : à l'étape sécurité, on le remplacera
 * par le nom de l'utilisateur lu dans le jeton JWT Keycloak.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of("system");
    }
}
