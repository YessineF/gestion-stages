package tn.iit.stages.dto;

import java.time.LocalDate;

public record LivrableDto(Long id, String titre, String url, LocalDate dateDepot) {
}
