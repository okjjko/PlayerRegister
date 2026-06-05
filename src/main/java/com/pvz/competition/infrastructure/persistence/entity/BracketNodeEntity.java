package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bracket_nodes")
public class BracketNodeEntity extends BaseEntity {

    @Column(name = "round_num", nullable = false)
    private int roundNum;

    @Column(nullable = false)
    private int position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seeded_player_id")
    private PlayerEntity seededPlayer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", unique = true)
    private MatchEntity match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private BracketNodeEntity parent;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "left_child_id", unique = true)
    private BracketNodeEntity leftChild;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "right_child_id", unique = true)
    private BracketNodeEntity rightChild;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bracket_tree_id", nullable = false)
    private BracketTreeEntity bracketTree;

    public int getRoundNum() { return roundNum; }
    public void setRoundNum(int roundNum) { this.roundNum = roundNum; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public PlayerEntity getSeededPlayer() { return seededPlayer; }
    public void setSeededPlayer(PlayerEntity seededPlayer) { this.seededPlayer = seededPlayer; }
    public MatchEntity getMatch() { return match; }
    public void setMatch(MatchEntity match) { this.match = match; }
    public BracketNodeEntity getParent() { return parent; }
    public void setParent(BracketNodeEntity parent) { this.parent = parent; }
    public BracketNodeEntity getLeftChild() { return leftChild; }
    public void setLeftChild(BracketNodeEntity leftChild) { this.leftChild = leftChild; }
    public BracketNodeEntity getRightChild() { return rightChild; }
    public void setRightChild(BracketNodeEntity rightChild) { this.rightChild = rightChild; }
    public BracketTreeEntity getBracketTree() { return bracketTree; }
    public void setBracketTree(BracketTreeEntity bracketTree) { this.bracketTree = bracketTree; }
}
