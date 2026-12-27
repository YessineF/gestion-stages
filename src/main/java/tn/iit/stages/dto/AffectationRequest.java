package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationRequest(@NotNull Long enseignantId) {
}
