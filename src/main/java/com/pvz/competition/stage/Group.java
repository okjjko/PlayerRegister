package com.pvz.competition.stage;

import com.pvz.competition.model.Match;
import com.pvz.competition.model.Player;
import com.pvz.competition.model.Score;
import com.pvz.competition.model.Track;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 小组 — 小组赛基本单位
 */
public class Group {
    private final String name;
    private final List<Player> players = new ArrayList<>();
    private final List<Track> tracks = new ArrayList<>();
    private final List<Match> matches = new ArrayList<>();
    private final Map<Player, Double> playerScores = new HashMap<>();
    private final Map<Player, Integer> playerWins = new HashMap<>();

    public Group(String name) {
        this.name = name;
    }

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
     * 生成循环赛对阵 — 每个选手与其他选手各比赛一次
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
     * 记录一场比赛的结果并更新小组积分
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
     * 获取小组排名（按胜场数降序，胜场相同按积分降序）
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

    @Override
    public String toString() {
        return "小组 " + name + " (" + players.size() + "人)";
    }
}
