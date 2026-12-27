package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ObservationRequest(
        @NotBlank @Size(max = 2000) String texte,
        @Size(max = 2000) String recommandation) {
}
