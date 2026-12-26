package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LivrableRequest(
        @NotBlank String titre,
        @NotBlank @Pattern(regexp = "https?://.+", message = "doit commencer par http:// ou https://") String url) {
}
