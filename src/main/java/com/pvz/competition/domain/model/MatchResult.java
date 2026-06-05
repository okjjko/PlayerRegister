package com.pvz.competition.domain.model;

import com.pvz.competition.domain.model.enums.MatchStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 比赛结果
 */
public class MatchResult {
    private String id;
    private final Match match;
    private Player winner;
    private Player loser;
    private final List<Score> scores = new ArrayList<>();
    private String details;

    public MatchResult(Match match) {
        this.match = match;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Match getMatch() { return match; }
    public Player getWinner() { return winner; }
    public Player getLoser() { return loser; }
    public List<Score> getScores() { return scores; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    /**
     * 记录比赛结果
     */
    public void recordResult(Player winner, Player loser) {
        this.winner = winner;
        this.loser = loser;
        this.match.setStatus(MatchStatus.COMPLETED);
    }

    /**
     * 添加成绩记录
     */
    public void addScore(Score score) {
        scores.add(score);
    }

    @Override
    public String toString() {
        return "结果: " + winner + " 胜 " + loser;
    }
}
