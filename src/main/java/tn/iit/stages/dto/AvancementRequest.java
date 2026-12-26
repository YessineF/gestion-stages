package tn.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record AvancementRequest(@Min(0) @Max(100) int avancement, @Size(max = 2000) String travaux) {
}
