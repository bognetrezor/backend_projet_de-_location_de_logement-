package cm.monlogement.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Classe principale de l'application MonLogement Backend
 * 
 * @author MonLogement Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class MonLogementBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonLogementBackendApplication.class, args);
        System.out.println("🏠 MonLogement Backend API démarrée avec succès !");
        System.out.println("📊 Swagger UI: http://localhost:8080/swagger-ui.html");
        System.out.println("🗃️  H2 Console: http://localhost:8080/h2-console");
    }
}
