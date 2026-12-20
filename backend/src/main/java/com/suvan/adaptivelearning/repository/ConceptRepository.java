package com.suvan.adaptivelearning.repository;

import com.suvan.adaptivelearning.entity.Concept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ConceptRepository extends JpaRepository<Concept, Long> {

    List<Concept> findByDomainSlug(String slug);

    @Query("""
           select distinct c from Concept c
           left join fetch c.prerequisites
           where c.domain.slug = :slug
           """)
    List<Concept> findAllWithPrerequisitesByDomainSlug(@Param("slug") String slug);
}