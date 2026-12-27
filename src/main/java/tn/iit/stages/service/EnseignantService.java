package tn.iit.stages.service;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.repository.EnseignantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    public List<Enseignant> lister() {
        return enseignantRepository.findAll();
    }

    public Enseignant trouver(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + id));
    }

    public Enseignant enregistrer(Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    public Enseignant creer(Enseignant enseignant) {
        if (enseignantRepository.existsByEmail(enseignant.getEmail())) {
            throw new IllegalStateException("Cette adresse e-mail est déjà utilisée");
        }
        return enseignantRepository.save(enseignant);
    }

    public Enseignant modifier(Long id, String nom, String email) {
        Enseignant enseignant = trouver(id);
        if (enseignantRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalStateException("Cette adresse e-mail est déjà utilisée");
        }
        enseignant.setNom(nom);
        enseignant.setEmail(email);
        return enseignantRepository.save(enseignant);
    }

    public void supprimer(Long id) {
        enseignantRepository.delete(trouver(id));
    }
}
