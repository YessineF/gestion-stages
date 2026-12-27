package tn.iit.stages.dto;

import java.util.List;

public record EtudiantEnseignantDto(
        Long id, String nom, String email, String classe, List<StageResumeDto> stages) {
}
