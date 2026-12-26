package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.service.EntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    public EntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    private String page(Model model) {
        model.addAttribute("liste", entrepriseService.lister());
        return "admin/entreprises";
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        return page(model);
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("entreprise", entrepriseService.trouver(id));
        return page(model);
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("entreprise") Entreprise entreprise, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return page(model);
        }
        entrepriseService.enregistrer(entreprise);
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
        return "redirect:/admin/entreprises";
    }
}
