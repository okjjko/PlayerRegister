package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.BracketTreeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BracketTreeRepository extends JpaRepository<BracketTreeEntity, UUID> {
}
