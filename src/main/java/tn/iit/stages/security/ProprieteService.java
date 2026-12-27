package tn.iit.stages.security;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.RoleCompte;
import tn.iit.stages.exception.AccesInterditException;
import tn.iit.stages.service.EspaceEnseignantService;
import tn.iit.stages.service.EtapeService;
import tn.iit.stages.service.StageService;

@Service
@Transactional(readOnly = true)
public class ProprieteService {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final EspaceEnseignantService espaceEnseignantService;

    public ProprieteService(StageService stageService, EtapeService etapeService,
            EspaceEnseignantService espaceEnseignantService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.espaceEnseignantService = espaceEnseignantService;
    }

    public void verifierStage(Long stageId, ComptePrincipal principal) {
        if (principal.getRoleCompte() == RoleCompte.ETUDIANT) {
            if (!stageService.trouver(stageId).getEtudiant().getId().equals(principal.getProfilId())) {
                throw new AccesInterditException("Ce stage ne vous appartient pas");
            }
        } else if (principal.getRoleCompte() == RoleCompte.ENSEIGNANT) {
            espaceEnseignantService.verifierStageEncadre(principal.getProfilId(), stageId);
        } else {
            throw new AccesInterditException("Accès interdit");
        }
    }

    public Long verifierEtapeEtudiante(Long etapeId, ComptePrincipal principal) {
        var etape = etapeService.trouver(etapeId);
        Long stageId = etape.getStage().getId();
        if (principal.getRoleCompte() != RoleCompte.ETUDIANT
                || !etape.getStage().getEtudiant().getId().equals(principal.getProfilId())) {
            throw new AccesInterditException("Cette étape ne vous appartient pas");
        }
        return stageId;
    }

    public Long trouverStageDeEtudiant(Long etudiantId) {
        return stageService.parEtudiant(etudiantId).stream()
                .reduce((first, second) -> second)
                .map(stage -> stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Aucun stage pour cet étudiant"));
    }
}
