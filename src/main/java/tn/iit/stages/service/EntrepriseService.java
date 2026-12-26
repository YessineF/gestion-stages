package tn.iit.stages.service;

import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.repository.EntrepriseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseService(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    public List<Entreprise> lister() {
        return entrepriseRepository.findAll();
    }

    public Entreprise trouver(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + id));
    }

    public Entreprise enregistrer(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    public void supprimer(Long id) {
        entrepriseRepository.delete(trouver(id));
    }
}
