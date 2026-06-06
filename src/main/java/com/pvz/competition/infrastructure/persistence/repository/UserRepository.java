package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.domain.model.enums.UserRole;
import com.pvz.competition.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByCredential(String credential);
    List<UserEntity> findByRole(UserRole role);
}
