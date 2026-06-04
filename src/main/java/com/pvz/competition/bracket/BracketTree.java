package com.pvz.competition.bracket;

import com.pvz.competition.model.Match;
import com.pvz.competition.model.Player;
import com.pvz.competition.model.enums.MatchFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * 对阵树 — 组合模式，递归表示淘汰赛对阵图
 */
public class BracketTree {
    private BracketNode root;
    private int totalRounds;

    public BracketTree() {}

    public BracketNode getRoot() { return root; }
    public void setRoot(BracketNode root) { this.root = root; }
    public int getTotalRounds() { return totalRounds; }
    public void setTotalRounds(int totalRounds) { this.totalRounds = totalRounds; }

    /**
     * 根据选手数量生成完整的淘汰赛对阵树
     * @param players 参赛选手列表（数量应为 2 的幂）
     * @param format 比赛格式
     */
    public void generate(List<Player> players, MatchFormat format) {
        int playerCount = players.size();
        this.totalRounds = (int) Math.ceil(Math.log(playerCount) / Math.log(2));
        int bracketSize = (int) Math.pow(2, totalRounds);

        // 生成树结构
        this.root = buildTree(totalRounds, 0, 1);

        // 将选手分配到叶子节点
        assignPlayersToLeaves(root, players, bracketSize, format);
    }

    /**
     * 递归构建树
     */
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

    /**
     * 将选手分配到叶子节点
     */
    private void assignPlayersToLeaves(BracketNode node, List<Player> players, int bracketSize, MatchFormat format) {
        if (node.isLeaf()) {
            // 按位置分配选手（轮空处理）
            int playerIndex = node.getPosition() - 1;
            if (playerIndex < players.size()) {
                node.setSeededPlayer(players.get(playerIndex));
            }
            return;
        }
        assignPlayersToLeaves(node.getLeftChild(), players, bracketSize, format);
        assignPlayersToLeaves(node.getRightChild(), players, bracketSize, format);

        // 非叶子节点：如果两个子节点都有种子选手，创建比赛
        checkAndCreateMatch(node, format);
    }

    /**
     * 检查并创建比赛
     */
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

    /**
     * 获取所有比赛（按轮次排列）
     */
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

    /**
     * 获取指定轮次的比赛
     */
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

    /**
     * 获取冠军（根节点比赛的胜者）
     */
    public Player getChampion() {
        if (root != null && root.getMatch() != null && root.getMatch().getResult() != null) {
            return root.getMatch().getResult().getWinner();
        }
        return null;
    }

    /**
     * 更新比赛 — 当一场比赛结束后，更新父节点
     */
    public void updateAfterMatch(Match completedMatch) {
        updateNode(root, completedMatch);
    }

    private boolean updateNode(BracketNode node, Match completedMatch) {
        if (node == null) return false;

        // 检查子节点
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
        } else if (leftWinner != null && rightWinner == null) {
            // 只有一个选手，等待另一个
        }
    }

    /**
     * 打印对阵树
     */
    public void printBracket() {
        printNode(root, 0);
    }

    private void printNode(BracketNode node, int indent) {
        if (node == null) return;
        String prefix = "  ".repeat(indent);
        System.out.println(prefix + node);
        printNode(node.getLeftChild(), indent + 1);
        printNode(node.getRightChild(), indent + 1);
    }
}
