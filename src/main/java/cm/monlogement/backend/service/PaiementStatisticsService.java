package cm.monlogement.backend.service;

import cm.monlogement.backend.entity.PaiementSimule;
import cm.monlogement.backend.repository.PaiementSimuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service pour les statistiques et calculs avancés des paiements
 */
@Service
public class PaiementStatisticsService {

    @Autowired
    private PaiementSimuleRepository paiementRepository;

    /**
     * Calcule le temps moyen de traitement des paiements en secondes
     */
    public Double getAverageProcessingTimeInSeconds() {
        List<PaiementSimule> processedPayments = paiementRepository.findProcessedSuccessfulPayments();
        
        if (processedPayments.isEmpty()) {
            return 0.0;
        }
        
        return processedPayments.stream()
            .filter(p -> p.getDateCreation() != null && p.getDateTraitement() != null)
            .mapToLong(p -> Duration.between(p.getDateCreation(), p.getDateTraitement()).getSeconds())
            .average()
            .orElse(0.0);
    }

    /**
     * Récupère les paiements des dernières 24 heures
     */
    public List<PaiementSimule> getPaiementsLast24Hours() {
        LocalDateTime limit = LocalDateTime.now().minusHours(24);
        return paiementRepository.findCreatedAfter(limit);
    }

    /**
     * Récupère les paiements de la dernière semaine
     */
    public List<PaiementSimule> getPaiementsLastWeek() {
        LocalDateTime limit = LocalDateTime.now().minusWeeks(1);
        return paiementRepository.findCreatedAfter(limit);
    }

    /**
     * Récupère le volume de transactions par jour
     */
    public Map<String, Object> getDailyTransactionVolume(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        LocalDateTime endDate = LocalDateTime.now();
        
        List<PaiementSimule> paiements = paiementRepository.findInDateRange(startDate, endDate);
        
        Map<String, List<PaiementSimule>> groupedByDay = paiements.stream()
            .collect(Collectors.groupingBy(p -> p.getDateCreation().toLocalDate().toString()));
        
        return groupedByDay.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> Map.of(
                    "count", entry.getValue().size(),
                    "total", entry.getValue().stream()
                        .filter(p -> p.getMontant() != null)
                        .mapToDouble(p -> p.getMontant().doubleValue())
                        .sum()
                )
            ));
    }

    /**
     * Calcule les statistiques mensuelles pour une année donnée
     */
    public Map<Integer, Map<String, Object>> getMonthlyStats(int year) {
        LocalDateTime startYear = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endYear = LocalDateTime.of(year, 12, 31, 23, 59, 59);
        
        List<PaiementSimule> paiements = paiementRepository.findInDateRange(startYear, endYear);
        
        Map<Integer, List<PaiementSimule>> groupedByMonth = paiements.stream()
            .collect(Collectors.groupingBy(p -> p.getDateCreation().getMonthValue()));
        
        return groupedByMonth.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> Map.of(
                    "reservations", entry.getValue().size(),
                    "revenus", entry.getValue().stream()
                        .filter(p -> p.getMontant() != null && p.getStatut().name().equals("SUCCESS"))
                        .mapToDouble(p -> p.getMontant().doubleValue())
                        .sum()
                )
            ));
    }

    /**
     * Récupère les paiements dans une plage de temps personnalisée
     */
    public List<PaiementSimule> getPaiementsInRange(LocalDateTime start, LocalDateTime end) {
        return paiementRepository.findInDateRange(start, end);
    }

    /**
     * Calcule la performance par opérateur
     */
    public Map<String, Object> getOperatorPerformance() {
        List<PaiementSimule> allPaiements = paiementRepository.findAll();
        
        Map<String, List<PaiementSimule>> groupedByOperator = allPaiements.stream()
            .collect(Collectors.groupingBy(p -> p.getOperateur().name()));
        
        return groupedByOperator.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    List<PaiementSimule> paiements = entry.getValue();
                    long totalCount = paiements.size();
                    long successCount = paiements.stream()
                        .mapToLong(p -> "SUCCESS".equals(p.getStatut().name()) ? 1 : 0)
                        .sum();
                    
                    return Map.of(
                        "total", totalCount,
                        "success", successCount,
                        "successRate", totalCount > 0 ? (double) successCount / totalCount * 100 : 0.0
                    );
                }
            ));
    }
}
