package tn.iit.stages.rest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.service.*;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final EspaceEnseignantService espaceService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final EtapeService etapeService;
    private final LivrableService livrableService;

    public EnseignantRestController(EnseignantService enseignantService, EtudiantService etudiantService,
            StageService stageService, EspaceEnseignantService espaceService, ReunionService reunionService,
            ObservationService observationService, EtapeService etapeService, LivrableService livrableService) {
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.espaceService = espaceService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.etapeService = etapeService;
        this.livrableService = livrableService;
    }

    @GetMapping
    public List<EnseignantDto> enseignants() {
        return enseignantService.lister().stream()
                .map(enseignant -> new EnseignantDto(
                        enseignant.getId(), enseignant.getNom(), enseignant.getEmail()))
                .toList();
    }

    @GetMapping("/{enseignantId}/etudiants")
    public List<EtudiantEnseignantDto> etudiants(@PathVariable Long enseignantId) {
        enseignantService.trouver(enseignantId);
        return etudiantService.parEncadrant(enseignantId).stream()
                .map(etudiant -> new EtudiantEnseignantDto(
                        etudiant.getId(), etudiant.getNom(), etudiant.getEmail(), etudiant.getClasse(),
                        stageService.parEtudiant(etudiant.getId()).stream()
                                .map(this::resume)
                                .toList()))
                .toList();
    }

    @GetMapping("/{enseignantId}/stages/{stageId}")
    public StageEnseignantDto stage(@PathVariable Long enseignantId, @PathVariable Long stageId) {
        return stageDto(espaceService.verifierStageEncadre(enseignantId, stageId));
    }

    @GetMapping("/{enseignantId}/stages/{stageId}/reunions")
    public List<ReunionDto> reunions(@PathVariable Long enseignantId, @PathVariable Long stageId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        return reunionService.parStage(stageId).stream().map(this::reunionDto).toList();
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDto ajouterReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @Valid @RequestBody ReunionRequest request) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        Reunion reunion = new Reunion();
        reunion.setDate(request.date());
        reunion.setCompteRendu(request.compteRendu());
        return reunionDto(reunionService.ajouter(stageId, reunion));
    }

    @PutMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}")
    public ReunionDto modifierReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @PathVariable Long reunionId, @Valid @RequestBody ReunionRequest request) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        espaceService.verifierReunionDuStage(stageId, reunionId);
        reunionService.modifier(stageId, reunionId, request.date(), request.compteRendu());
        return reunionDto(reunionService.trouver(reunionId));
    }

    @DeleteMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @PathVariable Long reunionId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        espaceService.verifierReunionDuStage(stageId, reunionId);
        reunionService.supprimer(stageId, reunionId);
    }

    @GetMapping("/{enseignantId}/stages/{stageId}/observations")
    public List<ObservationDto> observations(@PathVariable Long enseignantId, @PathVariable Long stageId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        return observationService.parStage(stageId).stream()
                .map(observation -> new ObservationDto(observation.getId(), observation.getTexte(),
                        observation.getRecommandation(), observation.getDate()))
                .toList();
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDto ajouterObservation(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @Valid @RequestBody ObservationRequest request) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        Observation observation = new Observation();
        observation.setTexte(request.texte());
        observation.setRecommandation(request.recommandation());
        Observation creee = observationService.ajouter(stageId, observation);
        return new ObservationDto(creee.getId(), creee.getTexte(),
                creee.getRecommandation(), creee.getDate());
    }

    @GetMapping("/{enseignantId}/stages/{stageId}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long enseignantId, @PathVariable Long stageId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        return etapeService.parStage(stageId).stream().map(this::etapeDto).toList();
    }

    @PostMapping("/{enseignantId}/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeDto ajouterEtape(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @Valid @RequestBody EtapeRequest request) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        EtapeStage etape = new EtapeStage();
        etape.setTitre(request.titre());
        return etapeDto(etapeService.ajouter(stageId, etape));
    }

    @PutMapping("/{enseignantId}/stages/{stageId}/etapes/{etapeId}/valider")
    public EtapeDto validerEtape(@PathVariable Long enseignantId, @PathVariable Long stageId,
            @PathVariable Long etapeId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        espaceService.verifierEtapeDuStage(stageId, etapeId);
        etapeService.valider(etapeId);
        return etapeDto(etapeService.trouver(etapeId));
    }

    @GetMapping("/{enseignantId}/stages/{stageId}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long enseignantId, @PathVariable Long stageId) {
        espaceService.verifierStageEncadre(enseignantId, stageId);
        return livrableService.parStage(stageId).stream()
                .map(livrable -> new LivrableDto(
                        livrable.getId(), livrable.getTitre(), livrable.getUrl(), livrable.getDateDepot()))
                .toList();
    }

    private StageResumeDto resume(Stage stage) {
        return new StageResumeDto(stage.getId(), stage.getSujet(), stage.getDateDebut(),
                stage.getDateFin(), stage.getStatut().name());
    }

    private StageEnseignantDto stageDto(Stage stage) {
        Etudiant etudiant = stage.getEtudiant();
        return new StageEnseignantDto(stage.getId(), stage.getSujet(), stage.getDateDebut(),
                stage.getDateFin(), stage.getStatut().name(), etudiant.getId(), etudiant.getNom(),
                etudiant.getClasse(), stage.getEntreprise().getNom());
    }

    private ReunionDto reunionDto(Reunion reunion) {
        return new ReunionDto(reunion.getId(), reunion.getDate(), reunion.getCompteRendu());
    }

    private EtapeDto etapeDto(EtapeStage etape) {
        return new EtapeDto(etape.getId(), etape.getTitre(), etape.getAvancement(),
                etape.getTravaux(), etape.getStatut().name());
    }
}
