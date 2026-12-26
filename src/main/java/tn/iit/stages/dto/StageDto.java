package tn.iit.stages.dto;

import java.time.LocalDate;

public record StageDto(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, String statut, String entreprise, String encadrant) {
}
