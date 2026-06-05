package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.GroupEntity;
import com.pvz.competition.infrastructure.persistence.entity.GroupStageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GroupRepository extends JpaRepository<GroupEntity, UUID> {
    List<GroupEntity> findByGroupStage(GroupStageEntity groupStage);
}
