package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.BracketNodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BracketNodeRepository extends JpaRepository<BracketNodeEntity, UUID> {

    @Query("SELECT n FROM BracketNodeEntity n WHERE n.bracketTree.id = :treeId")
    List<BracketNodeEntity> findAllByBracketTreeId(@Param("treeId") UUID treeId);

    @Query("SELECT n FROM BracketNodeEntity n WHERE n.bracketTree.id = :treeId AND n.roundNum = :round")
    List<BracketNodeEntity> findByBracketTreeIdAndRound(@Param("treeId") UUID treeId, @Param("round") int round);
}
