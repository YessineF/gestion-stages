package tn.iit.stages.rest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.service.EtapeService;
import tn.iit.stages.service.LivrableService;
import tn.iit.stages.service.ObservationService;

@RestController
@RequestMapping("/api")
public class SuiviRestController {

    private final EtapeService etapeService;
    private final LivrableService livrableService;
    private final ObservationService observationService;

    public SuiviRestController(EtapeService etapeService, LivrableService livrableService,
            ObservationService observationService) {
        this.etapeService = etapeService;
        this.livrableService = livrableService;
        this.observationService = observationService;
    }

    @GetMapping("/stages/{id}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long id) {
        return etapeService.parStage(id).stream().map(this::dto).toList();
    }

    @PutMapping("/etapes/{id}/avancement")
    public EtapeDto declarer(@PathVariable Long id, @Valid @RequestBody AvancementRequest request) {
        return dto(etapeService.declarer(id, request.avancement(), request.travaux()));
    }

    @GetMapping("/stages/{id}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long id) {
        return livrableService.parStage(id).stream().map(this::dto).toList();
    }

    @PostMapping("/stages/{id}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDto deposer(@PathVariable Long id, @Valid @RequestBody LivrableRequest request) {
        Livrable livrable = new Livrable();
        livrable.setTitre(request.titre());
        livrable.setUrl(request.url());
        return dto(livrableService.deposer(id, livrable));
    }

    @GetMapping("/stages/{id}/observations")
    public List<ObservationDto> observations(@PathVariable Long id) {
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
