package tn.esprit.smartwaste.wastemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MS4 - Waste Management Service : le moteur de décision de tri.
 * Il répond à la question « comment trier ? » à partir d'un code de catégorie ou d'un objet précis.
 * Il n'analyse pas d'image (rôle de MS6) et n'appelle aucun autre microservice :
 * ce sont les autres (MS1, MS6, le frontend) qui l'interrogent.
 */
@SpringBootApplication
public class WasteManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WasteManagementServiceApplication.class, args);
    }
}
