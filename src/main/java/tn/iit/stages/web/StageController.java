package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

@Controller
@RequestMapping("/admin/stages")
public class StageController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;

    public StageController(StageService stageService, EtudiantService etudiantService,
            EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
    }

    private String page(Model model) {
        model.addAttribute("liste", stageService.lister());
        model.addAttribute("stats", stageService.statistiques());
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("etudiants", etudiantService.lister());
        model.addAttribute("entreprises", entrepriseService.lister());
        return "admin/stages";
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("stage", new Stage());
        return page(model);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("stage") Stage stage, BindingResult result,
            @RequestParam Long etudiantId, @RequestParam Long entrepriseId, Model model) {
        if (result.hasErrors()) {
            return page(model);
        }
        stageService.creer(stage, etudiantId, entrepriseId);
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/statut")
    public String statut(@PathVariable Long id, @RequestParam StatutStage statut) {
        stageService.changerStatut(id, statut);
        return "redirect:/admin/stages";
    }
}
