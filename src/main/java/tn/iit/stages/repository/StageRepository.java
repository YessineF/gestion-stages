package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {
    Optional<Stage> findByEtudiantId(Long etudiantId);
    List<Stage> findByEntrepriseId(Long entrepriseId);
    long countByStatut(StatutStage statut);
}
