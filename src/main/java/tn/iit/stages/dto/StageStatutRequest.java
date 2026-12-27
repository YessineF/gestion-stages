package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StageStatutRequest(
        @NotBlank @Pattern(regexp = "EN_ATTENTE|EN_COURS|TERMINE") String statut) {
}
