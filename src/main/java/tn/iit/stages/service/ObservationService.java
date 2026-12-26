package tn.iit.stages.service;

import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final StageRepository stageRepository;

    public ObservationService(ObservationRepository observationRepository, StageRepository stageRepository) {
        this.observationRepository = observationRepository;
        this.stageRepository = stageRepository;
    }

    public List<Observation> parStage(Long stageId) {
        return observationRepository.findByStageIdOrderByDateDesc(stageId);
    }

    public Observation ajouter(Long stageId, Observation observation) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        observation.setStage(stage);
        return observationRepository.save(observation);
    }
}
