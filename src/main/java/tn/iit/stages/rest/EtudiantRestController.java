package tn.iit.stages.rest;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.EtudiantDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.security.ComptePrincipal;
import tn.iit.stages.security.ProprieteService;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final ProprieteService proprieteService;

    public EtudiantRestController(EtudiantService etudiantService, StageService stageService,
            ProprieteService proprieteService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.proprieteService = proprieteService;
    }

    @GetMapping
    public List<EtudiantDto> lister() {
        return etudiantService.lister().stream()
                .map(e -> new EtudiantDto(e.getId(), e.getNom(), e.getClasse()))
                .toList();
    }

    @GetMapping("/{id}/stage")
    public StageDto stage(@PathVariable Long id, @AuthenticationPrincipal ComptePrincipal principal) {
        if (!id.equals(principal.getProfilId())) {
            throw new tn.iit.stages.exception.AccesInterditException("Accès interdit");
        }
        return stagePour(id);
    }

    @GetMapping("/me/stage")
    public StageDto monStage(@AuthenticationPrincipal ComptePrincipal principal) {
        return stagePour(principal.getProfilId());
    }

    private StageDto stagePour(Long id) {
        List<Stage> stages = stageService.parEtudiant(id);
        if (stages.isEmpty()) {
            throw new EntityNotFoundException("Aucun stage pour cet étudiant");
        }
        Stage s = stages.get(stages.size() - 1);
        var encadrant = s.getEtudiant().getEncadrant();
        return new StageDto(s.getId(), s.getSujet(), s.getDateDebut(), s.getDateFin(), s.getStatut().name(),
                s.getEntreprise().getNom(), encadrant == null ? null : encadrant.getNom());
    }
}
