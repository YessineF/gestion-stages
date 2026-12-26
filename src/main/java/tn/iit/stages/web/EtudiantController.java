package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.EnseignantService;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public EtudiantController(EtudiantService etudiantService, EnseignantService enseignantService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    private String page(Model model) {
        model.addAttribute("liste", etudiantService.lister());
        model.addAttribute("enseignants", enseignantService.lister());
        return "admin/etudiants";
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return page(model);
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.trouver(id));
        return page(model);
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("etudiant") Etudiant etudiant, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return page(model);
        }
        if (etudiant.getId() != null) {
            etudiant.setEncadrant(etudiantService.trouver(etudiant.getId()).getEncadrant());
        }
        etudiantService.enregistrer(etudiant);
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/affecter")
    public String affecter(@PathVariable Long id, @RequestParam Long enseignantId) {
        etudiantService.affecter(id, enseignantId);
        return "redirect:/admin/etudiants";
    }
}
