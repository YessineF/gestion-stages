package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EtudiantRequest(
        @NotBlank String nom,
        @NotBlank @Email String email,
        @NotBlank String classe) {
}
