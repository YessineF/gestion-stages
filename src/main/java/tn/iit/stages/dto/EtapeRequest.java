package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;

public record EtapeRequest(@NotBlank String titre) {
}
