package com.pvz.competition.domain.model;

import com.pvz.competition.domain.model.enums.MatchFormat;
import com.pvz.competition.domain.model.enums.MatchStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 单场对决
 */
public class Match {
    private String id;
    private Player player1;
    private Player player2;
    private Track track;
    private MatchFormat format;
    private MatchStatus status;
    private LocalDateTime scheduledTime;
    private MatchResult result;

    public Match(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        this.format = MatchFormat.BO1;
        this.status = MatchStatus.SCHEDULED;
    }

    public Match(Player player1, Player player2, Track track) {
        this(player1, player2);
        this.track = track;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Player getPlayer1() { return player1; }
    public void setPlayer1(Player player1) { this.player1 = player1; }
    public Player getPlayer2() { return player2; }
    public void setPlayer2(Player player2) { this.player2 = player2; }
    public Track getTrack() { return track; }
    public void setTrack(Track track) { this.track = track; }
    public MatchFormat getFormat() { return format; }
    public void setFormat(MatchFormat format) { this.format = format; }
    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public MatchResult getResult() { return result; }
    public void setResult(MatchResult result) { this.result = result; }

    /**
     * 开始比赛
     */
    public void start() {
        if (status != MatchStatus.SCHEDULED) {
            throw new IllegalStateException("比赛 " + id + " 状态为 " + status + "，无法开始");
        }
        this.status = MatchStatus.IN_PROGRESS;
    }

    /**
     * 记录比赛结果
     */
    public MatchResult recordResult(Player winner) {
        if (status != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("比赛 " + id + " 状态为 " + status + "，无法记录结果");
        }
        Player loser = winner.equals(player1) ? player2 : player1;
        this.result = new MatchResult(this);
        this.result.recordResult(winner, loser);
        return this.result;
    }

    /**
     * 获取对手
     */
    public Player getOpponent(Player player) {
        if (player.equals(player1)) return player2;
        if (player.equals(player2)) return player1;
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Match match = (Match) o;
        return Objects.equals(id, match.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return player1 + " vs " + player2 + " [" + status + "]";
    }
}
