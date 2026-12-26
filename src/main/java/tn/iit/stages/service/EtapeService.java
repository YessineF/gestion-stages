package tn.iit.stages.service;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.repository.EtapeStageRepository;
import tn.iit.stages.repository.StageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class EtapeService {

    private final EtapeStageRepository etapeStageRepository;
    private final StageRepository stageRepository;

    public EtapeService(EtapeStageRepository etapeStageRepository, StageRepository stageRepository) {
        this.etapeStageRepository = etapeStageRepository;
        this.stageRepository = stageRepository;
    }

    public List<EtapeStage> parStage(Long stageId) {
        return etapeStageRepository.findByStageIdOrderByIdAsc(stageId);
    }

    public EtapeStage ajouter(Long stageId, EtapeStage etape) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        etape.setStage(stage);
        return etapeStageRepository.save(etape);
    }

    public EtapeStage declarer(Long id, int avancement, String travaux) {
        if (avancement < 0 || avancement > 100) {
            throw new IllegalArgumentException("L'avancement doit être entre 0 et 100");
        }
        EtapeStage etape = trouver(id);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new IllegalStateException("Cette étape est déjà validée");
        }
        etape.setAvancement(avancement);
        etape.setTravaux(travaux);
        etape.setStatut(StatutEtape.DECLAREE);
        return etape;
    }

    public void valider(Long id) {
        EtapeStage etape = trouver(id);
        if (etape.getStatut() != StatutEtape.DECLAREE) {
            throw new IllegalStateException("Seule une étape déclarée peut être validée");
        }
        etape.setStatut(StatutEtape.VALIDEE);
    }

    public EtapeStage trouver(Long id) {
        return etapeStageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etape introuvable : " + id));
    }
}
