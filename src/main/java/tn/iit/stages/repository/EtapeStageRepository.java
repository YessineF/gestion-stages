package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.EtapeStage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {
    List<EtapeStage> findByStageIdOrderByIdAsc(Long stageId);
}
