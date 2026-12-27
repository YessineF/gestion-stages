package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import tn.iit.stages.entity.*;
import tn.iit.stages.security.ComptePrincipal;
import tn.iit.stages.service.*;
import tn.iit.stages.exception.AccesInterditException;

@Controller
@RequestMapping("/enseignants")
public class EspaceEnseignantController {

    private static final String PAGE_STAGE = "/enseignants/{enseignantId}/stages/{stageId}";

    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final EtapeService etapeService;
    private final LivrableService livrableService;

    public EspaceEnseignantController(EnseignantService enseignantService, EtudiantService etudiantService,
            StageService stageService, ReunionService reunionService, ObservationService observationService,
            EtapeService etapeService, LivrableService livrableService) {
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.etapeService = etapeService;
        this.livrableService = livrableService;
    }

    @GetMapping
    public String choisir() {
        ComptePrincipal principal = principalCourant();
        return "redirect:/enseignants/" + principal.getProfilId() + "/etudiants";
    }

    @GetMapping("/{enseignantId}/etudiants")
    public String etudiants(@PathVariable Long enseignantId, Model model) {
        verifierIdentite(enseignantId);
        var etudiants = etudiantService.parEncadrant(enseignantId);
        model.addAttribute("enseignant", enseignantService.trouver(enseignantId));
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("stages", etudiants.stream()
                .flatMap(e -> stageService.parEtudiant(e.getId()).stream())
                .toList());
        return "enseignant/etudiants";
    }

    @GetMapping("/{enseignantId}/stages/{stageId}")
    public String stage(@PathVariable Long enseignantId, @PathVariable Long stageId, Model model) {
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("stage", verifier(enseignantId, stageId));
        model.addAttribute("reunions", reunionService.parStage(stageId));
        model.addAttribute("observations", observationService.parStage(stageId));
        model.addAttribute("etapes", etapeService.parStage(stageId));
        model.addAttribute("livrables", livrableService.parStage(stageId));
        return "enseignant/stage";
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/reunions")
    public String reunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @Valid @ModelAttribute Reunion reunion, BindingResult result) {
        verifier(enseignantId, stageId);
        if (result.hasErrors()) {
            throw new IllegalArgumentException("Date et compte rendu obligatoires");
        }
        reunionService.ajouter(stageId, reunion);
        return "redirect:" + PAGE_STAGE;
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}")
    public String modifierReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @PathVariable Long reunionId,
            @RequestParam("date") java.time.LocalDate date, @RequestParam String compteRendu) {
        verifier(enseignantId, stageId);
        reunionService.modifier(stageId, reunionId, date, compteRendu);
        return "redirect:" + PAGE_STAGE;
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @PathVariable Long reunionId) {
        verifier(enseignantId, stageId);
        reunionService.supprimer(stageId, reunionId);
        return "redirect:" + PAGE_STAGE;
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/observations")
    public String observation(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @Valid @ModelAttribute Observation observation, BindingResult result) {
        verifier(enseignantId, stageId);
        if (result.hasErrors()) {
            throw new IllegalArgumentException("L'observation est obligatoire");
        }
        observationService.ajouter(stageId, observation);
        return "redirect:" + PAGE_STAGE;
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/etapes")
    public String etape(@PathVariable Long enseignantId, @PathVariable Long stageId, @RequestParam String titre) {
        verifier(enseignantId, stageId);
        if (titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        EtapeStage etape = new EtapeStage();
        etape.setTitre(titre);
        etapeService.ajouter(stageId, etape);
        return "redirect:" + PAGE_STAGE;
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/etapes/{etapeId}/valider")
    public String valider(@PathVariable Long enseignantId, @PathVariable Long stageId, @PathVariable Long etapeId) {
        verifier(enseignantId, stageId);
        if (!etapeService.trouver(etapeId).getStage().getId().equals(stageId)) {
            throw new IllegalArgumentException("Cette étape n'appartient pas à ce stage");
        }
        etapeService.valider(etapeId);
        return "redirect:" + PAGE_STAGE;
    }

    private Stage verifier(Long enseignantId, Long stageId) {
        verifierIdentite(enseignantId);
        Stage stage = stageService.trouver(stageId);
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        if (encadrant == null || !encadrant.getId().equals(enseignantId)) {
            throw new AccesInterditException("Ce stage n'est pas encadré par cet enseignant");
        }
        return stage;
    }

    private void verifierIdentite(Long enseignantId) {
        if (!enseignantId.equals(principalCourant().getProfilId())) {
            throw new AccesInterditException("Accès interdit");
        }
    }

    private ComptePrincipal principalCourant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof ComptePrincipal principal)) {
            throw new AccesInterditException("Authentification requise");
        }
        return principal;
    }
}
