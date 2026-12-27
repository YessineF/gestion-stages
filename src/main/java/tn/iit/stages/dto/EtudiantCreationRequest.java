package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EtudiantCreationRequest(
        @NotBlank String nom,
        @NotBlank @Email String email,
        @NotBlank String classe,
        @NotBlank @Size(min = 10, max = 72) String motDePasse) {
}
