package tn.iit.stages.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.exception.AccesInterditException;

@Service
@Transactional
public class EspaceEnseignantService {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionService reunionService;
    private final EtapeService etapeService;

    public EspaceEnseignantService(EnseignantService enseignantService, StageService stageService,
            ReunionService reunionService, EtapeService etapeService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.etapeService = etapeService;
    }

    public Stage verifierStageEncadre(Long enseignantId, Long stageId) {
        Enseignant enseignant = enseignantService.trouver(enseignantId);
        Stage stage = stageService.trouver(stageId);
        if (stage.getEtudiant().getEncadrant() == null
                || !stage.getEtudiant().getEncadrant().getId().equals(enseignant.getId())) {
            throw new AccesInterditException("Ce stage n'est pas encadré par cet enseignant");
        }
        return stage;
    }

    public void verifierReunionDuStage(Long stageId, Long reunionId) {
        Reunion reunion = reunionService.trouver(reunionId);
        if (!reunion.getStage().getId().equals(stageId)) {
            throw new AccesInterditException("Cette réunion n'appartient pas à ce stage");
        }
    }

    public void verifierEtapeDuStage(Long stageId, Long etapeId) {
        EtapeStage etape = etapeService.trouver(etapeId);
        if (!etape.getStage().getId().equals(stageId)) {
            throw new AccesInterditException("Cette étape n'appartient pas à ce stage");
        }
    }
}
