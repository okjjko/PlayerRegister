package com.pvz.competition.domain.bracket;

import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.enums.MatchFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * 对阵树 — 组合模式，递归表示淘汰赛对阵图
 */
public class BracketTree {
    private String id;
    private BracketNode root;
    private int totalRounds;

    public BracketTree() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public BracketNode getRoot() { return root; }
    public void setRoot(BracketNode root) { this.root = root; }
    public int getTotalRounds() { return totalRounds; }
    public void setTotalRounds(int totalRounds) { this.totalRounds = totalRounds; }

    /**
     * 根据选手数量生成完整的淘汰赛对阵树
     */
    public void generate(List<Player> players, MatchFormat format) {
        int playerCount = players.size();
        this.totalRounds = (int) Math.ceil(Math.log(playerCount) / Math.log(2));
        int bracketSize = (int) Math.pow(2, totalRounds);

        this.root = buildTree(totalRounds, 0, 1);
        assignPlayersToLeaves(root, players, bracketSize, format);
    }

    private BracketNode buildTree(int round, int depth, int position) {
        BracketNode node = new BracketNode(round - depth, position);
        if (depth < round) {
            BracketNode left = buildTree(round, depth + 1, position * 2 - 1);
            BracketNode right = buildTree(round, depth + 1, position * 2);
            left.setParent(node);
            right.setParent(node);
            node.setLeftChild(left);
            node.setRightChild(right);
        }
        return node;
    }

    private void assignPlayersToLeaves(BracketNode node, List<Player> players, int bracketSize, MatchFormat format) {
        if (node.isLeaf()) {
            int playerIndex = node.getPosition() - 1;
            if (playerIndex < players.size()) {
                node.setSeededPlayer(players.get(playerIndex));
            }
            return;
        }
        assignPlayersToLeaves(node.getLeftChild(), players, bracketSize, format);
        assignPlayersToLeaves(node.getRightChild(), players, bracketSize, format);
        checkAndCreateMatch(node, format);
    }

    private void checkAndCreateMatch(BracketNode node, MatchFormat format) {
        Player leftPlayer = getPlayerFromChild(node.getLeftChild());
        Player rightPlayer = getPlayerFromChild(node.getRightChild());

        if (leftPlayer != null && rightPlayer != null) {
            Match match = new Match(leftPlayer, rightPlayer);
            match.setFormat(format);
            node.setMatch(match);
        }
    }

    private Player getPlayerFromChild(BracketNode child) {
        if (child == null) return null;
        if (child.getSeededPlayer() != null && child.getMatch() == null) {
            return child.getSeededPlayer();
        }
        if (child.getMatch() != null && child.getMatch().getResult() != null) {
            return child.getMatch().getResult().getWinner();
        }
        return null;
    }

    public List<Match> getAllMatches() {
        List<Match> matches = new ArrayList<>();
        collectMatches(root, matches);
        return matches;
    }

    private void collectMatches(BracketNode node, List<Match> matches) {
        if (node == null) return;
        if (node.getMatch() != null) {
            matches.add(node.getMatch());
        }
        collectMatches(node.getLeftChild(), matches);
        collectMatches(node.getRightChild(), matches);
    }

    public List<Match> getMatchesByRound(int round) {
        List<Match> matches = new ArrayList<>();
        collectMatchesByRound(root, round, matches);
        return matches;
    }

    private void collectMatchesByRound(BracketNode node, int round, List<Match> matches) {
        if (node == null) return;
        if (node.getRound() == round && node.getMatch() != null) {
            matches.add(node.getMatch());
        }
        collectMatchesByRound(node.getLeftChild(), round, matches);
        collectMatchesByRound(node.getRightChild(), round, matches);
    }

    public Player getChampion() {
        if (root != null && root.getMatch() != null && root.getMatch().getResult() != null) {
            return root.getMatch().getResult().getWinner();
        }
        return null;
    }

    public void updateAfterMatch(Match completedMatch) {
        updateNode(root, completedMatch);
    }

    private boolean updateNode(BracketNode node, Match completedMatch) {
        if (node == null) return false;

        if (node.getLeftChild() != null && node.getLeftChild().getMatch() == completedMatch) {
            promoteToParent(node);
            return true;
        }
        if (node.getRightChild() != null && node.getRightChild().getMatch() == completedMatch) {
            promoteToParent(node);
            return true;
        }

        return updateNode(node.getLeftChild(), completedMatch) ||
               updateNode(node.getRightChild(), completedMatch);
    }

    private void promoteToParent(BracketNode parent) {
        Player leftWinner = getPlayerFromChild(parent.getLeftChild());
        Player rightWinner = getPlayerFromChild(parent.getRightChild());

        if (leftWinner != null && rightWinner != null) {
            Match match = new Match(leftWinner, rightWinner);
            match.setFormat(parent.getLeftChild().getMatch() != null ?
                    parent.getLeftChild().getMatch().getFormat() : MatchFormat.BO1);
            parent.setMatch(match);
        }
    }
}
