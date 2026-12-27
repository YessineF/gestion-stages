package tn.iit.stages.rest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.service.EtapeService;
import tn.iit.stages.service.LivrableService;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.security.ComptePrincipal;
import tn.iit.stages.security.ProprieteService;

@RestController
@RequestMapping("/api")
public class SuiviRestController {

    private final EtapeService etapeService;
    private final LivrableService livrableService;
    private final ObservationService observationService;
    private final ProprieteService proprieteService;

    public SuiviRestController(EtapeService etapeService, LivrableService livrableService,
            ObservationService observationService, ProprieteService proprieteService) {
        this.etapeService = etapeService;
        this.livrableService = livrableService;
        this.observationService = observationService;
        this.proprieteService = proprieteService;
    }

    @GetMapping("/stages/{id}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long id, @AuthenticationPrincipal ComptePrincipal principal) {
        proprieteService.verifierStage(id, principal);
        return etapeService.parStage(id).stream().map(this::dto).toList();
    }

    @PutMapping("/etapes/{id}/avancement")
    public EtapeDto declarer(@PathVariable Long id, @Valid @RequestBody AvancementRequest request,
            @AuthenticationPrincipal ComptePrincipal principal) {
        proprieteService.verifierEtapeEtudiante(id, principal);
        return dto(etapeService.declarer(id, request.avancement(), request.travaux()));
    }

    @GetMapping("/stages/{id}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long id,
            @AuthenticationPrincipal ComptePrincipal principal) {
        proprieteService.verifierStage(id, principal);
        return livrableService.parStage(id).stream().map(this::dto).toList();
    }

    @PostMapping("/stages/{id}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDto deposer(@PathVariable Long id, @Valid @RequestBody LivrableRequest request,
            @AuthenticationPrincipal ComptePrincipal principal) {
        proprieteService.verifierStage(id, principal);
        Livrable livrable = new Livrable();
        livrable.setTitre(request.titre());
        livrable.setUrl(request.url());
        return dto(livrableService.deposer(id, livrable));
    }

    @GetMapping("/stages/{id}/observations")
    public List<ObservationDto> observations(@PathVariable Long id,
            @AuthenticationPrincipal ComptePrincipal principal) {
        proprieteService.verifierStage(id, principal);
        return observationService.parStage(id).stream()
                .map(o -> new ObservationDto(o.getId(), o.getTexte(), o.getRecommandation(), o.getDate()))
                .toList();
    }

    private EtapeDto dto(EtapeStage e) {
        return new EtapeDto(e.getId(), e.getTitre(), e.getAvancement(), e.getTravaux(), e.getStatut().name());
    }

    private LivrableDto dto(Livrable l) {
        return new LivrableDto(l.getId(), l.getTitre(), l.getUrl(), l.getDateDepot());
    }
}
