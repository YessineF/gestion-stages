package tn.iit.stages.rest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.service.*;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    public AdminRestController(EtudiantService etudiantService, EnseignantService enseignantService,
            EntrepriseService entrepriseService, StageService stageService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
    }

    @GetMapping("/etudiants")
    public List<AdminEtudiantDto> etudiants() {
        return etudiantService.lister().stream().map(this::dto).toList();
    }

    @PostMapping("/etudiants")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminEtudiantDto creerEtudiant(@Valid @RequestBody EtudiantCreationRequest request) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(request.nom());
        etudiant.setEmail(request.email());
        etudiant.setClasse(request.classe());
        return dto(etudiantService.creerAvecCompte(etudiant, request.motDePasse()));
    }

    @PutMapping("/etudiants/{id}")
    public AdminEtudiantDto modifierEtudiant(@PathVariable Long id,
            @Valid @RequestBody EtudiantRequest request) {
        return dto(etudiantService.modifier(id, request.nom(), request.email(), request.classe()));
    }

    @DeleteMapping("/etudiants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtudiant(@PathVariable Long id) {
        etudiantService.supprimer(id);
    }

    @PutMapping("/etudiants/{id}/encadrant")
    public AdminEtudiantDto affecterEncadrant(@PathVariable Long id,
            @Valid @RequestBody AffectationRequest request) {
        etudiantService.affecter(id, request.enseignantId());
        return dto(etudiantService.trouver(id));
    }

    @GetMapping("/enseignants")
    public List<EnseignantDto> enseignants() {
        return enseignantService.lister().stream().map(this::dto).toList();
    }

    @PostMapping("/enseignants")
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDto creerEnseignant(@Valid @RequestBody EnseignantCreationRequest request) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(request.nom());
        enseignant.setEmail(request.email());
        return dto(enseignantService.creerAvecCompte(enseignant, request.motDePasse()));
    }

    @PutMapping("/enseignants/{id}")
    public EnseignantDto modifierEnseignant(@PathVariable Long id,
            @Valid @RequestBody EnseignantRequest request) {
        return dto(enseignantService.modifier(id, request.nom(), request.email()));
    }

    @DeleteMapping("/enseignants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEnseignant(@PathVariable Long id) {
        enseignantService.supprimer(id);
    }

    @GetMapping("/entreprises")
    public List<EntrepriseDto> entreprises() {
        return entrepriseService.lister().stream().map(this::dto).toList();
    }

    @PostMapping("/entreprises")
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDto creerEntreprise(@Valid @RequestBody EntrepriseRequest request) {
        Entreprise entreprise = new Entreprise();
        appliquer(request, entreprise);
        return dto(entrepriseService.enregistrer(entreprise));
    }

    @PutMapping("/entreprises/{id}")
    public EntrepriseDto modifierEntreprise(@PathVariable Long id,
            @Valid @RequestBody EntrepriseRequest request) {
        Entreprise entreprise = entrepriseService.trouver(id);
        appliquer(request, entreprise);
        return dto(entrepriseService.enregistrer(entreprise));
    }

    @DeleteMapping("/entreprises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEntreprise(@PathVariable Long id) {
        entrepriseService.supprimer(id);
    }

    @GetMapping("/stages")
    public List<AdminStageDto> stages() {
        return stageService.lister().stream().map(this::dto).toList();
    }

    @PostMapping("/stages")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminStageDto creerStage(@Valid @RequestBody StageRequest request) {
        Stage stage = new Stage();
        stage.setSujet(request.sujet());
        stage.setDateDebut(request.dateDebut());
        stage.setDateFin(request.dateFin());
        return dto(stageService.creer(stage, request.etudiantId(), request.entrepriseId()));
    }

    @PutMapping("/stages/{id}/statut")
    public AdminStageDto changerStatut(@PathVariable Long id,
            @Valid @RequestBody StageStatutRequest request) {
        stageService.changerStatut(id, StatutStage.valueOf(request.statut()));
        return dto(stageService.trouver(id));
    }

    @GetMapping("/statistiques")
    public StatistiquesDto statistiques() {
        var stats = stageService.statistiques();
        return new StatistiquesDto(
                stats.get(StatutStage.EN_ATTENTE),
                stats.get(StatutStage.EN_COURS),
                stats.get(StatutStage.TERMINE));
    }

    private AdminEtudiantDto dto(Etudiant etudiant) {
        Enseignant encadrant = etudiant.getEncadrant();
        return new AdminEtudiantDto(etudiant.getId(), etudiant.getNom(), etudiant.getEmail(),
                etudiant.getClasse(), encadrant == null ? null : encadrant.getId(),
                encadrant == null ? null : encadrant.getNom());
    }

    private EnseignantDto dto(Enseignant enseignant) {
        return new EnseignantDto(enseignant.getId(), enseignant.getNom(), enseignant.getEmail());
    }

    private EntrepriseDto dto(Entreprise entreprise) {
        return new EntrepriseDto(entreprise.getId(), entreprise.getNom(),
                entreprise.getAdresse(), entreprise.getContact());
    }

    private AdminStageDto dto(Stage stage) {
        Etudiant etudiant = stage.getEtudiant();
        Enseignant encadrant = etudiant.getEncadrant();
        return new AdminStageDto(stage.getId(), stage.getSujet(), stage.getDateDebut(),
                stage.getDateFin(), stage.getStatut().name(), etudiant.getId(), etudiant.getNom(),
                stage.getEntreprise().getId(), stage.getEntreprise().getNom(),
                encadrant == null ? null : encadrant.getId(),
                encadrant == null ? null : encadrant.getNom());
    }

    private void appliquer(EntrepriseRequest request, Entreprise entreprise) {
        entreprise.setNom(request.nom());
        entreprise.setAdresse(request.adresse());
        entreprise.setContact(request.contact());
    }
}
