package tn.iit.stages.dto;

import java.time.LocalDate;

public record ObservationDto(Long id, String texte, String recommandation, LocalDate date) {
}
