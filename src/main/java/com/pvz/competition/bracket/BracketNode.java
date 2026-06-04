package com.pvz.competition.bracket;

import com.pvz.competition.model.Match;
import com.pvz.competition.model.Player;

import java.util.Objects;

/**
 * 对阵树节点 — 组合模式，对应一场比赛
 */
public class BracketNode {
    private final String id;
    private Match match;
    private BracketNode parent;
    private BracketNode leftChild;
    private BracketNode rightChild;
    private int round;
    private int position;
    private Player seededPlayer;

    private static int counter = 0;

    public BracketNode(int round, int position) {
        this.id = "NODE-" + (++counter);
        this.round = round;
        this.position = position;
    }

    public String getId() { return id; }
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    public BracketNode getParent() { return parent; }
    public void setParent(BracketNode parent) { this.parent = parent; }
    public BracketNode getLeftChild() { return leftChild; }
    public void setLeftChild(BracketNode leftChild) { this.leftChild = leftChild; }
    public BracketNode getRightChild() { return rightChild; }
    public void setRightChild(BracketNode rightChild) { this.rightChild = rightChild; }
    public int getRound() { return round; }
    public void setRound(int round) { this.round = round; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public Player getSeededPlayer() { return seededPlayer; }
    public void setSeededPlayer(Player seededPlayer) { this.seededPlayer = seededPlayer; }

    public boolean isLeaf() {
        return leftChild == null && rightChild == null;
    }

    public boolean isRoot() {
        return parent == null;
    }

    /**
     * 当子节点比赛完成后，将胜者提升到此节点
     */
    public void promoteWinner() {
        if (match != null && match.getResult() != null) {
            return; // 已有结果
        }

        Player leftWinner = null;
        Player rightWinner = null;

        if (leftChild != null) {
            leftWinner = getChildWinner(leftChild);
        }
        if (rightChild != null) {
            rightWinner = getChildWinner(rightChild);
        }

        // 如果是叶子节点且有种子选手
        if (isLeaf() && seededPlayer != null) {
            if (leftWinner != null) {
                // 种子选手对左侧胜者
            }
        }

        if (leftWinner != null && rightWinner != null) {
            this.match = new Match(leftWinner, rightWinner);
        }
    }

    private Player getChildWinner(BracketNode child) {
        if (child.seededPlayer != null && child.match == null) {
            return child.seededPlayer;
        }
        if (child.match != null && child.match.getResult() != null) {
            return child.match.getResult().getWinner();
        }
        return null;
    }

    @Override
    public String toString() {
        String desc = "R" + round + "P" + position;
        if (match != null) {
            desc += " " + match;
        } else if (seededPlayer != null) {
            desc += " [" + seededPlayer + "]";
        }
        return desc;
    }
}
