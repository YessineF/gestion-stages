package tn.iit.stages.service;

import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    public void supprimer(Long id) {
        reunionRepository.deleteById(id);
    }
}
