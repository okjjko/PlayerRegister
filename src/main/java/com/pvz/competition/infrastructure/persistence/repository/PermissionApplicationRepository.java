package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.domain.model.enums.ApplicationStatus;
import com.pvz.competition.infrastructure.persistence.entity.PermissionApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PermissionApplicationRepository extends JpaRepository<PermissionApplicationEntity, UUID> {
    List<PermissionApplicationEntity> findByStatus(ApplicationStatus status);
    List<PermissionApplicationEntity> findAllByOrderByCreatedAtDesc();
}
