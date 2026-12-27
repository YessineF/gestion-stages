package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthentificationRequest(
        @NotBlank @Email String email,
        @NotBlank String motDePasse) {
}
