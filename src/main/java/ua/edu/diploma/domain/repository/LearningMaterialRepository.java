package ua.edu.diploma.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.diploma.domain.entity.LearningMaterial;

import java.util.List;
import java.util.Optional;

public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {

    List<LearningMaterial> findByPublishedTrueOrderByOrderIndexAsc();

    Optional<LearningMaterial> findByIdAndPublishedTrue(Long id);
}
