package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.bracket.BracketTree;
import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.enums.MatchFormat;
import com.pvz.competition.domain.model.enums.MatchStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 淘汰赛阶段
 */
public class KnockoutStage extends CompetitionStage {
    private BracketTree bracket;
    private List<String> roundNames;
    private MatchFormat matchFormat;

    public KnockoutStage(String name, int order) {
        super(name, order);
        this.bracket = new BracketTree();
        this.roundNames = new ArrayList<>();
        this.matchFormat = MatchFormat.BO1;
    }

    public BracketTree getBracket() { return bracket; }
    public void setBracket(BracketTree bracket) { this.bracket = bracket; }
    public List<String> getRoundNames() { return roundNames; }
    public void setRoundNames(List<String> roundNames) { this.roundNames = roundNames; }
    public MatchFormat getMatchFormat() { return matchFormat; }
    public void setMatchFormat(MatchFormat matchFormat) { this.matchFormat = matchFormat; }

    @Override
    protected void doInitialize(List<Player> stagePlayers) {
        List<Player> adjustedPlayers = adjustPlayerCount(stagePlayers);
        bracket.generate(adjustedPlayers, matchFormat);
    }

    private List<Player> adjustPlayerCount(List<Player> original) {
        int size = original.size();
        int nextPowerOfTwo = (int) Math.pow(2, Math.ceil(Math.log(size) / Math.log(2)));
        if (size == nextPowerOfTwo) {
            return original;
        }
        List<Player> adjusted = new ArrayList<>(original);
        while (adjusted.size() < nextPowerOfTwo) {
            adjusted.add(null);
        }
        return adjusted;
    }

    public void processByes() {
        List<Match> allMatches = bracket.getAllMatches();
        for (Match match : new ArrayList<>(allMatches)) {
            if (match.getPlayer1() == null || match.getPlayer2() == null) {
                Player winner = match.getPlayer1() != null ? match.getPlayer1() : match.getPlayer2();
                if (winner != null) {
                    match.start();
                    match.recordResult(winner);
                    bracket.updateAfterMatch(match);
                }
            }
        }
    }

    public List<Match> getMatchesByRound(int round) {
        return bracket.getMatchesByRound(round);
    }

    public Match getNextMatch() {
        return bracket.getAllMatches().stream()
                .filter(m -> m.getStatus() == MatchStatus.SCHEDULED)
                .findFirst()
                .orElse(null);
    }

    public void playMatch(Match match, Player winner) {
        match.start();
        match.recordResult(winner);
        bracket.updateAfterMatch(match);
    }

    public Player getChampion() {
        return bracket.getChampion();
    }

    @Override
    public List<Player> getRankings() {
        List<Player> rankings = new ArrayList<>();
        Player champion = bracket.getChampion();
        if (champion != null) {
            rankings.add(champion);
        }
        return rankings;
    }

    @Override
    public boolean isCompleted() {
        return bracket.getChampion() != null;
    }

    public String getRoundName(int round) {
        if (roundNames != null && round - 1 >= 0 && round - 1 < roundNames.size()) {
            return roundNames.get(round - 1);
        }
        int totalRounds = bracket.getTotalRounds();
        if (round == totalRounds) return "决赛";
        if (round == totalRounds - 1) return "半决赛";
        if (round == totalRounds - 2) return "四分之一决赛";
        return "第" + round + "轮";
    }

    @Override
    public String toString() {
        return super.toString() + " (淘汰赛)";
    }
}
