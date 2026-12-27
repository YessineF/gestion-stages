package tn.iit.stages.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Compte;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    @EntityGraph(attributePaths = {"enseignant", "etudiant"})
    Optional<Compte> findByEmailIgnoreCase(String email);

    Optional<Compte> findByEnseignantId(Long enseignantId);

    Optional<Compte> findByEtudiantId(Long etudiantId);
}
