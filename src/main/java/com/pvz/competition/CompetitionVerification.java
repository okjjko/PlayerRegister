package com.pvz.competition;

import com.pvz.competition.bracket.BracketTree;
import com.pvz.competition.model.*;
import com.pvz.competition.model.enums.*;
import com.pvz.competition.rule.TopNRule;
import com.pvz.competition.stage.*;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 比赛信息管理系统 — 验证程序
 */
public class CompetitionVerification {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("  比赛信息管理系统 — 验证程序");
        System.out.println("============================================\n");

        try { testVenueAndTrack(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testPlayerRegistration(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testTrackCapacity(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testTrackMaintenance(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testGroupStage(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testGroupToKnockout(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testFullKnockout(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        try { testFullCompetitionFlow(); passed++; }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ 失败: " + e.getMessage()); }

        System.out.println("\n============================================");
        System.out.println("  结果: " + passed + " 通过, " + failed + " 失败");
        System.out.println("============================================");
    }

    // ============================================================
    // 验证1: 创建 Venue + Track，验证 Track 属于 Venue
    // ============================================================
    static void testVenueAndTrack() {
        System.out.println("--- 验证1: 创建场地和赛道 ---");

        Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
        Track track1 = venue.addTrack("T1", "赛道A", 10);
        Track track2 = venue.addTrack("T2", "赛道B", 8);
        Track track3 = venue.addTrack("T3", "赛道C", 12);

        assert venue.getTracks().size() == 3 : "应有3条赛道";
        assert track1.getVenue().getName().equals("阳光体育馆") : "赛道应属于场地";
        assert track1.getVenue().equals(venue) : "赛道应属于场地";
        assert track1.getStatus() == TrackStatus.ACTIVE : "默认应为ACTIVE";

        track2.setStatus(TrackStatus.MAINTENANCE);
        assert track2.getStatus() == TrackStatus.MAINTENANCE;

        System.out.println("  场地: " + venue);
        for (Track t : venue.getTracks()) {
            System.out.println("    - " + t);
        }
        System.out.println("  [PASS] 场地和赛道关系正确\n");
    }

    // ============================================================
    // 验证2: 创建 Player，注册到 Track，验证 PlayerRegistration 状态
    // ============================================================
    static void testPlayerRegistration() {
        System.out.println("--- 验证2: 选手报名赛道 ---");

        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        Track track = venue.addTrack("T1", "赛道A", 5);

        Player p1 = new Player("P1", "张三", "红队", "zhangsan@test.com");
        Player p2 = new Player("P2", "李四", "蓝队", "lisi@test.com");

        PlayerRegistration reg1 = track.registerPlayer(p1);
        PlayerRegistration reg2 = track.registerPlayer(p2);

        assert reg1.getStatus() == RegistrationStatus.PENDING : "应为PENDING";
        assert track.getRegistrations().size() == 2 : "应有2条报名";
        assert p1.getRegistrations().size() == 1 : "应有1条报名";

        reg1.confirm();
        assert reg1.getStatus() == RegistrationStatus.CONFIRMED : "应为CONFIRMED";

        reg2.cancel();
        assert reg2.getStatus() == RegistrationStatus.CANCELLED : "应为CANCELLED";

        System.out.println("  " + reg1);
        System.out.println("  " + reg2);
        System.out.println("  [PASS] 报名记录状态正确\n");
    }

    static void testTrackCapacity() {
        System.out.println("--- 验证2b: 赛道容量限制 ---");

        Venue venue = new Venue("V1", "体育馆", "北京");
        Track track = venue.addTrack("T1", "赛道A", 2);

        track.registerPlayer(new Player("P1", "张三", null, null));
        track.registerPlayer(new Player("P2", "李四", null, null));

        boolean caught = false;
        try {
            track.registerPlayer(new Player("P3", "王五", null, null));
        } catch (IllegalStateException e) {
            caught = true;
        }
        assert caught : "应抛出异常";
        System.out.println("  [PASS] 容量限制正常\n");
    }

    static void testTrackMaintenance() {
        System.out.println("--- 验证2c: 维护中赛道不允许报名 ---");

        Venue venue = new Venue("V1", "体育馆", "北京");
        Track track = venue.addTrack("T1", "赛道A", 10);
        track.setStatus(TrackStatus.MAINTENANCE);

        boolean caught = false;
        try {
            track.registerPlayer(new Player("P1", "张三", null, null));
        } catch (IllegalStateException e) {
            caught = true;
        }
        assert caught : "应抛出异常";
        System.out.println("  [PASS] 维护状态限制正常\n");
    }

    // ============================================================
    // 验证3: 创建 Competition，添加 GroupStage，验证分组逻辑
    // ============================================================
    static void testGroupStage() {
        System.out.println("--- 验证3: 小组赛分组逻辑 (8人分2组) ---");

        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        for (int i = 1; i <= 5; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        List<Player> players = createPlayers(8);

        Competition comp = new Competition("C1", "PVZ锦标赛");
        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 1);
        groupStage.setAdvancementRule(new TopNRule(1));
        groupStage.setAssignmentStrategy(GroupAssignmentStrategy.SEEDED);

        comp.addStage(groupStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);

        assert comp.getRegisteredPlayers().size() == 8;

        comp.startCompetition();
        assert comp.getStatus() == CompetitionStatus.IN_PROGRESS;

        List<Group> groups = groupStage.getGroups();
        assert groups.size() == 2 : "应有2组";
        assert groups.get(0).getPlayers().size() == 4 : "每组4人";
        assert groups.get(1).getPlayers().size() == 4 : "每组4人";

        groupStage.assignTracks(venue.getTracks());

        for (Group group : groups) {
            // C(4,2) = 6
            assert group.getMatches().size() == 6 : "每组6场比赛";
        }

        for (Group g : groups) {
            System.out.println("  " + g + ": " + g.getPlayers());
        }
        System.out.println("  [PASS] 8人分2组，每组4人6场比赛\n");
    }

    // ============================================================
    // 验证4: GroupStage → KnockoutStage，验证对阵树构建
    // ============================================================
    static void testGroupToKnockout() {
        System.out.println("--- 验证4: 小组赛 → 淘汰赛 ---");

        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        for (int i = 1; i <= 5; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        List<Player> players = createPlayers(8);

        Competition comp = new Competition("C1", "PVZ锦标赛");

        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 1);
        groupStage.setAdvancementRule(new TopNRule(2));

        KnockoutStage knockoutStage = new KnockoutStage("淘汰赛", 2);
        knockoutStage.setMatchFormat(MatchFormat.BO3);

        comp.addStage(groupStage);
        comp.addStage(knockoutStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);
        comp.startCompetition();

        // 模拟小组赛
        for (Group group : groupStage.getGroups()) {
            for (Match match : group.getMatches()) {
                Player winner = match.getPlayer1();
                group.recordMatchResult(match, winner, 100, 50);
            }
        }
        groupStage.checkCompletion();
        assert groupStage.isCompleted() : "小组赛应完成";

        List<Player> advancing = groupStage.getAdvancingPlayers();
        assert advancing.size() == 4 : "应4人晋级";
        System.out.println("  小组赛晋级: " + advancing);

        comp.advanceToNextStage();
        BracketTree bracket = knockoutStage.getBracket();
        assert bracket.getRoot() != null : "对阵树应有根节点";

        System.out.println("  对阵树:");
        bracket.printBracket();
        System.out.println("  [PASS] 晋级和对阵树构建正确\n");
    }

    // ============================================================
    // 验证5: 淘汰赛完整流程，最终冠军产生
    // ============================================================
    static void testFullKnockout() {
        System.out.println("--- 验证5: 8人淘汰赛完整流程 ---");

        List<Player> players = createPlayers(8);

        Competition comp = new Competition("C1", "淘汰赛测试");
        KnockoutStage knockout = new KnockoutStage("淘汰赛", 1);
        knockout.setMatchFormat(MatchFormat.BO1);

        comp.addStage(knockout);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);
        comp.startCompetition();

        BracketTree bracket = knockout.getBracket();
        assert bracket.getTotalRounds() == 3 : "8人应有3轮";

        System.out.println("  初始对阵树:");
        bracket.printBracket();

        // 逐轮比赛
        for (int round = 1; round <= 3; round++) {
            List<Match> roundMatches = knockout.getMatchesByRound(round);
            System.out.println("\n  " + knockout.getRoundName(round) + " (" + roundMatches.size() + "场):");
            for (Match match : roundMatches) {
                if (match.getStatus() == MatchStatus.SCHEDULED
                        && match.getPlayer1() != null && match.getPlayer2() != null) {
                    Player winner = match.getPlayer1();
                    knockout.playMatch(match, winner);
                    System.out.println("    " + match.getPlayer1() + " 胜 " + match.getPlayer2());
                }
            }
        }

        Player champion = knockout.getChampion();
        assert champion != null : "应有冠军";
        assert knockout.isCompleted() : "淘汰赛应完成";

        System.out.println("\n  冠军: " + champion);
        System.out.println("  [PASS] 淘汰赛完整流程正确\n");
    }

    // ============================================================
    // 综合测试: 小组赛 + 淘汰赛完整流程
    // ============================================================
    static void testFullCompetitionFlow() {
        System.out.println("--- 综合测试: 16人 → 小组赛 → 淘汰赛 → 冠军 ---");

        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        for (int i = 1; i <= 8; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        List<Player> players = createPlayers(16);

        Competition comp = new Competition("C1", "植物大战僵尸超级联赛");

        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 2);
        groupStage.setAdvancementRule(new TopNRule(2));
        groupStage.assignTracks(venue.getTracks());

        KnockoutStage knockoutStage = new KnockoutStage("淘汰赛", 2);
        knockoutStage.setMatchFormat(MatchFormat.BO3);

        comp.addStage(groupStage);
        comp.addStage(knockoutStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);

        System.out.println("  赛事: " + comp);

        comp.startCompetition();
        assert groupStage.getGroups().size() == 4 : "应有4组";

        System.out.println("\n  --- 小组赛阶段 ---");
        for (Group group : groupStage.getGroups()) {
            System.out.println("  " + group + ": " + group.getPlayers());
        }

        // 模拟小组赛
        for (Group group : groupStage.getGroups()) {
            for (Match match : group.getMatches()) {
                group.recordMatchResult(match, match.getPlayer1(), 100, 50);
            }
        }
        groupStage.checkCompletion();
        assert groupStage.isCompleted();

        List<Player> advancing = groupStage.getAdvancingPlayers();
        assert advancing.size() == 8 : "应8人晋级";
        System.out.println("  晋级: " + advancing);

        // 小组排名
        for (Group group : groupStage.getGroups()) {
            System.out.println("  " + group.getName() + "组排名:");
            List<Player> rankings = group.getRankings();
            for (int i = 0; i < rankings.size(); i++) {
                Player p = rankings.get(i);
                System.out.println("    " + (i + 1) + ". " + p + " (胜:" + group.getPlayerWins(p) + ")");
            }
        }

        // 进入淘汰赛
        comp.advanceToNextStage();
        System.out.println("\n  --- 淘汰赛阶段 ---");

        for (int round = 1; round <= 3; round++) {
            List<Match> roundMatches = knockoutStage.getMatchesByRound(round);
            System.out.println("  " + knockoutStage.getRoundName(round) + ":");
            for (Match match : roundMatches) {
                if (match.getStatus() == MatchStatus.SCHEDULED
                        && match.getPlayer1() != null && match.getPlayer2() != null) {
                    Player winner = match.getPlayer1();
                    knockoutStage.playMatch(match, winner);
                    System.out.println("    " + match.getPlayer1() + " 胜 " + match.getPlayer2());
                }
            }
        }

        Player champion = knockoutStage.getChampion();
        assert champion != null : "应有冠军";
        assert knockoutStage.isCompleted();

        System.out.println("\n  最终冠军: " + champion);
        System.out.println("  [PASS] 综合测试全部正确\n");
    }

    // ============================================================
    // 辅助方法
    // ============================================================
    static List<Player> createPlayers(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new Player("P" + i, "选手" + i, "队伍" + ((i - 1) / 4 + 1), null))
                .collect(Collectors.toList());
    }
}
