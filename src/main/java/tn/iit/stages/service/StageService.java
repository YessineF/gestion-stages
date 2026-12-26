package tn.iit.stages.service;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
@Transactional
public class StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;

    public StageService(StageRepository stageRepository, EtudiantRepository etudiantRepository, EntrepriseRepository entrepriseRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    public List<Stage> lister() {
        return stageRepository.findAll();
    }

    public Stage trouver(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + id));
    }

    public List<Stage> parEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantId(etudiantId);
    }

    public Stage creer(Stage stage, Long etudiantId, Long entrepriseId) {
        if (stage.getDateFin().isBefore(stage.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit suivre la date de début");
        }
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant introuvable : " + etudiantId));
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + entrepriseId));
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        return stageRepository.save(stage);
    }

    public void changerStatut(Long id, StatutStage statut) {
        trouver(id).setStatut(statut);
    }

    public Map<StatutStage, Long> statistiques() {
        Map<StatutStage, Long> stats = new LinkedHashMap<>();
        for (StatutStage statut : StatutStage.values()) {
            stats.put(statut, stageRepository.countByStatut(statut));
        }
        return stats;
    }
}
