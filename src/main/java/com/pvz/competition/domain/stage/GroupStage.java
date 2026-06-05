package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.Track;
import com.pvz.competition.domain.model.enums.GroupAssignmentStrategy;
import com.pvz.competition.domain.model.enums.MatchStatus;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 小组赛阶段
 */
public class GroupStage extends CompetitionStage {
    private final List<Group> groups = new ArrayList<>();
    private int playersPerGroup;
    private int tracksPerGroup;
    private GroupAssignmentStrategy assignmentStrategy;

    public GroupStage(String name, int order, int playersPerGroup, int tracksPerGroup) {
        super(name, order);
        this.playersPerGroup = playersPerGroup;
        this.tracksPerGroup = tracksPerGroup;
        this.assignmentStrategy = GroupAssignmentStrategy.RANDOM;
    }

    public List<Group> getGroups() { return groups; }
    public int getPlayersPerGroup() { return playersPerGroup; }
    public void setPlayersPerGroup(int playersPerGroup) { this.playersPerGroup = playersPerGroup; }
    public int getTracksPerGroup() { return tracksPerGroup; }
    public void setTracksPerGroup(int tracksPerGroup) { this.tracksPerGroup = tracksPerGroup; }
    public GroupAssignmentStrategy getAssignmentStrategy() { return assignmentStrategy; }
    public void setAssignmentStrategy(GroupAssignmentStrategy strategy) { this.assignmentStrategy = strategy; }

    @Override
    protected void doInitialize(List<Player> stagePlayers) {
        groups.clear();
        createGroups(stagePlayers);
    }

    private void createGroups(List<Player> stagePlayers) {
        List<Player> sortedPlayers = assignPlayers(stagePlayers);

        int groupCount = (int) Math.ceil((double) sortedPlayers.size() / playersPerGroup);
        for (int i = 0; i < groupCount; i++) {
            Group group = new Group(String.valueOf((char) ('A' + i)));
            groups.add(group);
        }

        for (int i = 0; i < sortedPlayers.size(); i++) {
            int groupIndex;
            switch (assignmentStrategy) {
                case SNAKE:
                    int round = i / groupCount;
                    int posInRound = i % groupCount;
                    groupIndex = (round % 2 == 0) ? posInRound : (groupCount - 1 - posInRound);
                    break;
                case SEEDED:
                    groupIndex = i % groupCount;
                    break;
                case RANDOM:
                default:
                    groupIndex = i % groupCount;
                    break;
            }
            groups.get(groupIndex).addPlayer(sortedPlayers.get(i));
        }

        for (Group group : groups) {
            group.generateRoundRobinMatches();
        }
    }

    private List<Player> assignPlayers(List<Player> stagePlayers) {
        List<Player> result = new ArrayList<>(stagePlayers);
        if (assignmentStrategy == GroupAssignmentStrategy.RANDOM) {
            Collections.shuffle(result, new Random());
        } else if (assignmentStrategy == GroupAssignmentStrategy.SEEDED) {
            result.sort(Comparator.comparingInt(p ->
                    p.getRegistrations().stream()
                            .mapToInt(r -> r.getSeedRank())
                            .filter(rank -> rank > 0)
                            .min()
                            .orElse(Integer.MAX_VALUE)));
        }
        return result;
    }

    public void assignTracks(List<Track> availableTracks) {
        int trackIndex = 0;
        for (Group group : groups) {
            for (int t = 0; t < tracksPerGroup && trackIndex < availableTracks.size(); t++) {
                group.addTrack(availableTracks.get(trackIndex));
                trackIndex++;
            }
        }
    }

    public List<Match> getAllMatches() {
        return groups.stream()
                .flatMap(g -> g.getMatches().stream())
                .collect(Collectors.toList());
    }

    @Override
    public List<Player> getRankings() {
        List<Player> allRanked = new ArrayList<>();
        for (Group group : groups) {
            allRanked.addAll(group.getRankings());
        }
        return allRanked;
    }

    @Override
    public List<Player> getAdvancingPlayers() {
        if (advancementRule == null) {
            throw new IllegalStateException("阶段 " + name + " 未设置晋级规则");
        }
        List<Player> allAdvancing = new ArrayList<>();
        for (Group group : groups) {
            List<Player> groupRankings = group.getRankings();
            List<Player> groupAdvancing = advancementRule.getAdvancingPlayers(groupRankings);
            allAdvancing.addAll(groupAdvancing);
        }
        return allAdvancing;
    }

    @Override
    public boolean isCompleted() {
        return groups.stream().allMatch(this::isGroupCompleted);
    }

    private boolean isGroupCompleted(Group group) {
        return group.getMatches().stream().allMatch(m ->
                m.getStatus() == MatchStatus.COMPLETED);
    }

    public void checkCompletion() {
        if (isCompleted()) {
            complete();
        }
    }

    @Override
    public String toString() {
        return super.toString() + " (" + groups.size() + "个小组)";
    }
}
