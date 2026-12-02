package tn.esprit.smartwaste.wastemanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Titre et description de la documentation Swagger : http://localhost:8084/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI wasteManagementOpenApi() {
        return new OpenAPI().info(new Info()
                .title("MS4 - Waste Management Service")
                .version("0.0.1")
                .description("Moteur de décision de tri de Smart Waste & Recycling : catégories, objets (FR/AR/EN), "
                        + "règles de tri, consignes de séparation, valorisation et estimation d'impact écologique."));
    }
}
