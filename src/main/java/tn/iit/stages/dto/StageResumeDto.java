package tn.iit.stages.dto;

import java.time.LocalDate;

public record StageResumeDto(
        Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, String statut) {
}
