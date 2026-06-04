package com.pvz.competition.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 选手成绩
 */
public class Score {
    private final String id;
    private final Player player;
    private double value;
    private long time; // 用时（秒）
    private int rank;
    private final Map<String, Object> metadata = new HashMap<>();

    private static int counter = 0;

    public Score(Player player, double value) {
        this.id = "SCORE-" + (++counter);
        this.player = player;
        this.value = value;
        this.time = 0;
        this.rank = 0;
    }

    public String getId() { return id; }
    public Player getPlayer() { return player; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public Map<String, Object> getMetadata() { return metadata; }

    @Override
    public String toString() {
        return player + ": " + value + " (排名:" + rank + ")";
    }
}
