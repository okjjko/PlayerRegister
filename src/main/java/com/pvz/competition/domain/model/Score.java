package com.pvz.competition.domain.model;

import java.util.HashMap;
import java.util.Map;

/**
 * 选手成绩
 */
public class Score {
    private String id;
    private final Player player;
    private double value;
    private long time;
    private int rank;
    private final Map<String, Object> metadata = new HashMap<>();

    public Score(Player player, double value) {
        this.player = player;
        this.value = value;
        this.time = 0;
        this.rank = 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
