package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.Track;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 小组 — 小组赛基本单位
 */
public class Group {
    private String id;
    private final String name;
    private final List<Player> players = new ArrayList<>();
    private final List<Track> tracks = new ArrayList<>();
    private final List<Match> matches = new ArrayList<>();
    private final Map<Player, Double> playerScores = new HashMap<>();
    private final Map<Player, Integer> playerWins = new HashMap<>();

    public Group(String name) {
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public List<Player> getPlayers() { return players; }
    public List<Track> getTracks() { return tracks; }
    public List<Match> getMatches() { return matches; }

    public void addPlayer(Player player) {
        players.add(player);
        playerScores.put(player, 0.0);
        playerWins.put(player, 0);
    }

    public void addTrack(Track track) {
        tracks.add(track);
    }

    /**
     * 生成循环赛对阵
     */
    public void generateRoundRobinMatches() {
        matches.clear();
        int trackIndex = 0;
        for (int i = 0; i < players.size(); i++) {
            for (int j = i + 1; j < players.size(); j++) {
                Track track = tracks.isEmpty() ? null : tracks.get(trackIndex % tracks.size());
                Match match = new Match(players.get(i), players.get(j), track);
                matches.add(match);
                trackIndex++;
            }
        }
    }

    /**
     * 记录比赛结果并更新积分
     */
    public void recordMatchResult(Match match, Player winner, double score1, double score2) {
        match.start();
        match.recordResult(winner);

        Player loser = match.getOpponent(winner);
        playerWins.put(winner, playerWins.getOrDefault(winner, 0) + 1);
        playerScores.put(winner, playerScores.getOrDefault(winner, 0.0) + score1);
        playerScores.put(loser, playerScores.getOrDefault(loser, 0.0) + score2);
    }

    /**
     * 获取小组排名（按胜场降序，同胜场按积分降序）
     */
    public List<Player> getRankings() {
        return players.stream()
                .sorted((p1, p2) -> {
                    int winsCompare = Integer.compare(
                            playerWins.getOrDefault(p2, 0),
                            playerWins.getOrDefault(p1, 0));
                    if (winsCompare != 0) return winsCompare;
                    return Double.compare(
                            playerScores.getOrDefault(p2, 0.0),
                            playerScores.getOrDefault(p1, 0.0));
                })
                .collect(Collectors.toList());
    }

    public double getPlayerScore(Player player) {
        return playerScores.getOrDefault(player, 0.0);
    }

    public int getPlayerWins(Player player) {
        return playerWins.getOrDefault(player, 0);
    }

    public void setPlayerScore(Player player, double score) {
        playerScores.put(player, score);
    }

    public void setPlayerWins(Player player, int wins) {
        playerWins.put(player, wins);
    }

    @Override
    public String toString() {
        return "小组 " + name + " (" + players.size() + "人)";
    }
}
