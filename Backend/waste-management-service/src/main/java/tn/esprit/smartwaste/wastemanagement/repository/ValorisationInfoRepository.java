package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.ValorisationInfo;

import java.util.List;

public interface ValorisationInfoRepository extends JpaRepository<ValorisationInfo, Long> {
    List<ValorisationInfo> findByCategoryCode(String categoryCode);
}
