package tn.iit.stages.dto;

import java.time.LocalDate;

public record AdminStageDto(
        Long id,
        String sujet,
        LocalDate dateDebut,
        LocalDate dateFin,
        String statut,
        Long etudiantId,
        String etudiantNom,
        Long entrepriseId,
        String entreprise,
        Long encadrantId,
        String encadrant) {
}
