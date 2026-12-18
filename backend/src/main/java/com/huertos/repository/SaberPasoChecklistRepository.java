package com.huertos.repository;

import com.huertos.model.SaberPasoChecklist;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaberPasoChecklistRepository extends JpaRepository<SaberPasoChecklist, Long> {

    List<SaberPasoChecklist> findBySaberAncestralIdOrderByOrdenAsc(Long saberAncestralId);

    long countBySaberAncestralId(Long saberAncestralId);
}
