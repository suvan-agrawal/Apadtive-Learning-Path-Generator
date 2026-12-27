package com.suvan.adaptivelearning.repository;

import com.suvan.adaptivelearning.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
}
