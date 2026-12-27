package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record StageRequest(
        @NotBlank String sujet,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull Long etudiantId,
        @NotNull Long entrepriseId) {
}
