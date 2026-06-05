package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.bracket.BracketNode;
import com.pvz.competition.domain.bracket.BracketTree;
import com.pvz.competition.domain.model.Match;
import com.pvz.competition.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class BracketMapper {

    private final MatchMapper matchMapper;
    private final PlayerMapper playerMapper;

    public BracketMapper(MatchMapper matchMapper, PlayerMapper playerMapper) {
        this.matchMapper = matchMapper;
        this.playerMapper = playerMapper;
    }

    /**
     * 从数据库加载的所有节点重建完整的 BracketTree 领域对象
     */
    public BracketTree toDomain(BracketTreeEntity treeEntity, List<BracketNodeEntity> nodeEntities) {
        if (treeEntity == null) return null;

        BracketTree tree = new BracketTree();
        tree.setId(treeEntity.getId().toString());
        tree.setTotalRounds(treeEntity.getTotalRounds() != null ? treeEntity.getTotalRounds() : 0);

        if (nodeEntities == null || nodeEntities.isEmpty()) return tree;

        // 将所有节点实体转为领域节点，按 ID 索引
        Map<UUID, BracketNode> nodeMap = new HashMap<>();
        Map<UUID, BracketNodeEntity> entityMap = nodeEntities.stream()
                .collect(Collectors.toMap(BracketNodeEntity::getId, Function.identity()));

        for (BracketNodeEntity ne : nodeEntities) {
            BracketNode node = new BracketNode(ne.getRoundNum(), ne.getPosition());
            node.setId(ne.getId().toString());
            if (ne.getSeededPlayer() != null) {
                node.setSeededPlayer(playerMapper.toDomain(ne.getSeededPlayer()));
            }
            if (ne.getMatch() != null) {
                node.setMatch(matchMapper.toDomain(ne.getMatch()));
            }
            nodeMap.put(ne.getId(), node);
        }

        // 重建父子关系
        for (BracketNodeEntity ne : nodeEntities) {
            BracketNode node = nodeMap.get(ne.getId());
            if (ne.getParent() != null && ne.getParent().getId() != null) {
                node.setParent(nodeMap.get(ne.getParent().getId()));
            }
            if (ne.getLeftChild() != null && ne.getLeftChild().getId() != null) {
                node.setLeftChild(nodeMap.get(ne.getLeftChild().getId()));
            }
            if (ne.getRightChild() != null && ne.getRightChild().getId() != null) {
                node.setRightChild(nodeMap.get(ne.getRightChild().getId()));
            }
        }

        // 设置根节点
        if (treeEntity.getRootNode() != null && treeEntity.getRootNode().getId() != null) {
            tree.setRoot(nodeMap.get(treeEntity.getRootNode().getId()));
        }

        return tree;
    }

    /**
     * 将领域 BracketTree 转为实体列表（用于持久化）
     */
    public BracketTreeEntity toTreeEntity(BracketTree domain) {
        if (domain == null) return null;
        BracketTreeEntity entity = new BracketTreeEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setTotalRounds(domain.getTotalRounds());
        return entity;
    }

    /**
     * 收集树中所有节点并转为实体（扁平列表，方便批量保存）
     */
    public List<BracketNodeEntity> toNodeEntities(BracketTree domain) {
        if (domain == null || domain.getRoot() == null) return List.of();

        List<BracketNodeEntity> entities = new ArrayList<>();
        Map<String, BracketNodeEntity> domainToEntity = new HashMap<>();

        // 先遍历创建所有节点实体
        collectNodes(domain.getRoot(), entities, domainToEntity);

        // 再设置父子关系
        for (BracketNodeEntity ne : entities) {
            BracketNode node = findNodeById(domain.getRoot(), ne.getId().toString());
            if (node == null) continue;
            if (node.getParent() != null && node.getParent().getId() != null) {
                ne.setParent(domainToEntity.get(node.getParent().getId()));
            }
            if (node.getLeftChild() != null && node.getLeftChild().getId() != null) {
                ne.setLeftChild(domainToEntity.get(node.getLeftChild().getId()));
            }
            if (node.getRightChild() != null && node.getRightChild().getId() != null) {
                ne.setRightChild(domainToEntity.get(node.getRightChild().getId()));
            }
        }

        return entities;
    }

    private void collectNodes(BracketNode node, List<BracketNodeEntity> entities,
                              Map<String, BracketNodeEntity> cache) {
        if (node == null) return;

        BracketNodeEntity entity = new BracketNodeEntity();
        if (node.getId() != null) {
            entity.setId(UUID.fromString(node.getId()));
        }
        entity.setRoundNum(node.getRound());
        entity.setPosition(node.getPosition());
        if (node.getSeededPlayer() != null) {
            var playerEntity = new PlayerEntity();
            playerEntity.setId(UUID.fromString(node.getSeededPlayer().getId()));
            entity.setSeededPlayer(playerEntity);
        }
        if (node.getMatch() != null) {
            entity.setMatch(matchMapper.toEntity(node.getMatch()));
        }

        entities.add(entity);
        if (node.getId() != null) {
            cache.put(node.getId(), entity);
        }

        collectNodes(node.getLeftChild(), entities, cache);
        collectNodes(node.getRightChild(), entities, cache);
    }

    private BracketNode findNodeById(BracketNode node, String id) {
        if (node == null) return null;
        if (id.equals(node.getId())) return node;
        BracketNode found = findNodeById(node.getLeftChild(), id);
        if (found != null) return found;
        return findNodeById(node.getRightChild(), id);
    }
}
