package tn.iit.stages.dto;

public record AdminEtudiantDto(Long id, String nom, String email, String classe,
        Long encadrantId, String encadrantNom) {
}
