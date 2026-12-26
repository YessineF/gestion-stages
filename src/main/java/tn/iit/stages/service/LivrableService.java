package tn.iit.stages.service;

import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;

    public LivrableService(LivrableRepository livrableRepository, StageRepository stageRepository) {
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
    }

    public List<Livrable> parStage(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    public Livrable deposer(Long stageId, Livrable livrable) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        livrable.setStage(stage);
        return livrableRepository.save(livrable);
    }
}
