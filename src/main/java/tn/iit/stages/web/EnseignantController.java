package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.service.EnseignantService;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

    private final EnseignantService enseignantService;

    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    private String page(Model model) {
        model.addAttribute("liste", enseignantService.lister());
        return "admin/enseignants";
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        return page(model);
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("enseignant", enseignantService.trouver(id));
        return page(model);
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("enseignant") Enseignant enseignant, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return page(model);
        }
        enseignantService.enregistrer(enseignant);
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
        return "redirect:/admin/enseignants";
    }
}
