package tn.iit.stages.dto;

import java.time.LocalDate;

public record ReunionDto(Long id, LocalDate date, String compteRendu) {
}
