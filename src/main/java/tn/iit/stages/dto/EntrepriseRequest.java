package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;

public record EntrepriseRequest(
        @NotBlank String nom,
        String adresse,
        String contact) {
}
