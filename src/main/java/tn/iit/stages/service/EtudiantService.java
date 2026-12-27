package tn.iit.stages.service;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final CompteRepository compteRepository;
    private final CompteService compteService;

    public EtudiantService(EtudiantRepository etudiantRepository, EnseignantRepository enseignantRepository,
            CompteRepository compteRepository, CompteService compteService) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.compteRepository = compteRepository;
        this.compteService = compteService;
    }

    public List<Etudiant> lister() {
        return etudiantRepository.findAll();
    }

    public Etudiant trouver(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant introuvable : " + id));
    }

    public Etudiant enregistrer(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    public Etudiant modifier(Long id, String nom, String email, String classe) {
        Etudiant etudiant = trouver(id);
        if (etudiantRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalStateException("Cette adresse e-mail est déjà utilisée");
        }
        etudiant.setNom(nom);
        etudiant.setEmail(email);
        etudiant.setClasse(classe);
        compteRepository.findByEtudiantId(id).ifPresent(compte -> compte.setEmail(email.trim().toLowerCase()));
        return etudiantRepository.save(etudiant);
    }

    public Etudiant creer(Etudiant etudiant) {
        if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
            throw new IllegalStateException("Cette adresse e-mail est déjà utilisée");
        }
        return etudiantRepository.save(etudiant);
    }

    public Etudiant creerAvecCompte(Etudiant etudiant, String motDePasse) {
        Etudiant cree = creer(etudiant);
        compteService.creerPourEtudiant(cree, motDePasse);
        return cree;
    }

    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        compteRepository.findByEtudiantId(id).ifPresent(compteRepository::delete);
        etudiantRepository.delete(etudiant);
    }

    public List<Etudiant> parEncadrant(Long enseignantId) {
        return etudiantRepository.findByEncadrantId(enseignantId);
    }

    public void affecter(Long etudiantId, Long enseignantId) {
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + enseignantId));
        trouver(etudiantId).setEncadrant(enseignant);
    }
}
