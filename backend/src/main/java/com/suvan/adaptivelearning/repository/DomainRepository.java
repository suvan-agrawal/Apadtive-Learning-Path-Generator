package com.suvan.adaptivelearning.repository;

import com.suvan.adaptivelearning.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DomainRepository extends JpaRepository<Domain, Long> {

    Optional<Domain> findBySlug(String slug);
}