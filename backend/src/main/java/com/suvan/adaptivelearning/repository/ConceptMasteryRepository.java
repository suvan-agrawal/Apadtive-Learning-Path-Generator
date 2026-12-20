package com.suvan.adaptivelearning.repository;

import com.suvan.adaptivelearning.entity.ConceptMastery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ConceptMasteryRepository extends JpaRepository<ConceptMastery, Long> {

    Optional<ConceptMastery> findByUserIdAndConceptId(Long userId, Long conceptId);

    // the naive version: concepts load lazily (N+1)
    List<ConceptMastery> findByUserId(Long userId);

    // the fixed version: one query, concept loaded together
    @Query("select m from ConceptMastery m join fetch m.concept where m.user.id = :userId")
    List<ConceptMastery> findByUserIdWithConcept(@Param("userId") Long userId);
}