package com.pvz.competition.model;

import com.pvz.competition.model.enums.MatchStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 比赛结果
 */
public class MatchResult {
    private final String id;
    private final Match match;
    private Player winner;
    private Player loser;
    private final List<Score> scores = new ArrayList<>();
    private String details;

    private static int counter = 0;

    public MatchResult(Match match) {
        this.id = "RESULT-" + (++counter);
        this.match = match;
    }

    public String getId() { return id; }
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
