package tn.iit.stages.dto;

import java.time.LocalDate;

public record StageEnseignantDto(
        Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, String statut,
        Long etudiantId, String etudiantNom, String etudiantClasse, String entreprise) {
}
