package cm.monlogement.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test de base pour vérifier que l'application démarre correctement
 */
@SpringBootTest
@ActiveProfiles("test")
class MonLogementBackendApplicationTests {

    @Test
    void contextLoads() {
        // Ce test vérifie simplement que le contexte Spring se charge correctement
        // Si ce test passe, cela signifie que :
        // - Toutes les beans sont configurées correctement
        // - Les repositories fonctionnent
        // - La configuration de sécurité est valide
        // - Les services peuvent être injectés
    }
}
