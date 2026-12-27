package tn.iit.stages.service;

import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageRepository stageRepository;

    public ReunionService(ReunionRepository reunionRepository, StageRepository stageRepository) {
        this.reunionRepository = reunionRepository;
        this.stageRepository = stageRepository;
    }

    public List<Reunion> parStage(Long stageId) {
        return reunionRepository.findByStageIdOrderByDateDesc(stageId);
    }

    public Reunion ajouter(Long stageId, Reunion reunion) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        reunion.setStage(stage);
        return reunionRepository.save(reunion);
    }

    public Reunion trouver(Long id) {
        return reunionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable : " + id));
    }

    public void modifier(Long stageId, Long reunionId, LocalDate date, String compteRendu) {
        if (compteRendu.isBlank()) {
            throw new IllegalArgumentException("Le compte rendu est obligatoire");
        }
        Reunion reunion = trouver(stageId, reunionId);
        reunion.setDate(date);
        reunion.setCompteRendu(compteRendu);
    }

    public void supprimer(Long stageId, Long reunionId) {
        reunionRepository.delete(trouver(stageId, reunionId));
    }

    private Reunion trouver(Long stageId, Long reunionId) {
        return reunionRepository.findById(reunionId)
                .filter(r -> r.getStage().getId().equals(stageId))
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable : " + reunionId));
    }
}
