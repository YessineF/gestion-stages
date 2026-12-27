package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ReunionRequest(
        @NotNull LocalDate date,
        @NotBlank @Size(max = 2000) String compteRendu) {
}
