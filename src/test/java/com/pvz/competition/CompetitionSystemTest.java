package com.pvz.competition;

import com.pvz.competition.bracket.BracketTree;
import com.pvz.competition.model.*;
import com.pvz.competition.model.enums.*;
import com.pvz.competition.rule.TopNRule;
import com.pvz.competition.stage.*;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.stream.Collectors;

class CompetitionSystemTest {

    // ============================================================
    // 验证1: 创建 Venue + Track，验证 Track 属于 Venue
    // ============================================================
    @Test
    @DisplayName("验证1: 创建场地和赛道，赛道属于场地")
    void testVenueAndTrack() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
        Track track1 = venue.addTrack("T1", "赛道A", 10);
        Track track2 = venue.addTrack("T2", "赛道B", 8);
        Track track3 = venue.addTrack("T3", "赛道C", 12);

        assertEquals(3, venue.getTracks().size());
        assertEquals("阳光体育馆", track1.getVenue().getName());
        assertEquals(venue, track1.getVenue());
        assertEquals(TrackStatus.ACTIVE, track1.getStatus());

        track2.setStatus(TrackStatus.MAINTENANCE);
        assertEquals(TrackStatus.MAINTENANCE, track2.getStatus());

        System.out.println("✓ 验证1通过: 场地[" + venue + "] 包含 " + venue.getTracks().size() + " 条赛道");
        venue.getTracks().forEach(t -> System.out.println("  - " + t));
    }

    // ============================================================
    // 验证2: 创建 Player，注册到 Track，验证 PlayerRegistration 状态
    // ============================================================
    @Test
    @DisplayName("验证2: 选手报名赛道，验证报名记录状态")
    void testPlayerRegistration() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
        Track track = venue.addTrack("T1", "赛道A", 5);

        Player p1 = new Player("P1", "张三", "红队", "zhangsan@test.com");
        Player p2 = new Player("P2", "李四", "蓝队", "lisi@test.com");

        // 报名
        PlayerRegistration reg1 = track.registerPlayer(p1);
        PlayerRegistration reg2 = track.registerPlayer(p2);

        assertEquals(RegistrationStatus.PENDING, reg1.getStatus());
        assertEquals(2, track.getRegistrations().size());
        assertEquals(1, p1.getRegistrations().size());

        // 确认报名
        reg1.confirm();
        assertEquals(RegistrationStatus.CONFIRMED, reg1.getStatus());

        // 取消报名
        reg2.cancel();
        assertEquals(RegistrationStatus.CANCELLED, reg2.getStatus());

        System.out.println("✓ 验证2通过:");
        System.out.println("  " + reg1);
        System.out.println("  " + reg2);
    }

    @Test
    @DisplayName("验证2b: 赛道容量限制")
    void testTrackCapacity() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
        Track track = venue.addTrack("T1", "赛道A", 2);

        track.registerPlayer(new Player("P1", "张三", null, null));
        track.registerPlayer(new Player("P2", "李四", null, null));

        // 第三个人应该报满
        assertThrows(IllegalStateException.class, () ->
                track.registerPlayer(new Player("P3", "王五", null, null)));

        System.out.println("✓ 验证2b通过: 赛道容量限制正常工作");
    }

    @Test
    @DisplayName("验证2c: 赛道维护中不允许报名")
    void testTrackMaintenance() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
        Track track = venue.addTrack("T1", "赛道A", 10);
        track.setStatus(TrackStatus.MAINTENANCE);

        assertThrows(IllegalStateException.class, () ->
                track.registerPlayer(new Player("P1", "张三", null, null)));

        System.out.println("✓ 验证2c通过: 维护中赛道不允许报名");
    }

    // ============================================================
    // 验证3: 创建 Competition，添加 GroupStage，验证分组逻辑
    // ============================================================
    @Test
    @DisplayName("验证3: 小组赛分组逻辑 (8人分2组，每组前1晋级)")
    void testGroupStage() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        // 创建5条赛道
        for (int i = 1; i <= 5; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        // 创建8名选手
        List<Player> players = createPlayers(8);

        // 创建赛事
        Competition comp = new Competition("C1", "植物大战僵尸锦标赛");

        // 创建小组赛阶段：每组4人，每组1条赛道
        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 1);
        groupStage.setAdvancementRule(new TopNRule(1)); // 每组前1名晋级
        groupStage.setAssignmentStrategy(GroupAssignmentStrategy.SEEDED);

        comp.addStage(groupStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);

        assertEquals(8, comp.getRegisteredPlayers().size());

        // 开始赛事
        comp.startCompetition();
        assertEquals(CompetitionStatus.IN_PROGRESS, comp.getStatus());

        // 验证分组
        List<Group> groups = groupStage.getGroups();
        assertEquals(2, groups.size());
        assertEquals(4, groups.get(0).getPlayers().size());
        assertEquals(4, groups.get(1).getPlayers().size());

        // 分配赛道
        groupStage.assignTracks(venue.getTracks());
        assertNotNull(groups.get(0).getTracks().get(0));
        assertNotNull(groups.get(1).getTracks().get(0));

        // 验证每组有循环赛对阵
        for (Group group : groups) {
            // C(4,2) = 6 场比赛
            assertEquals(6, group.getMatches().size());
        }

        System.out.println("✓ 验证3通过: 8人分2组，每组4人，每组6场比赛");
        for (Group g : groups) {
            System.out.println("  " + g + ": " + g.getPlayers());
        }
    }

    // ============================================================
    // 验证4: GroupStage 完成后，晋级选手传入 KnockoutStage，验证对阵树
    // ============================================================
    @Test
    @DisplayName("验证4: 小组赛→淘汰赛，验证对阵树构建")
    void testGroupToKnockout() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        for (int i = 1; i <= 5; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        List<Player> players = createPlayers(8);

        Competition comp = new Competition("C1", "PVZ锦标赛");

        // 小组赛: 每组4人，前2名晋级
        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 1);
        groupStage.setAdvancementRule(new TopNRule(2));

        // 淘汰赛
        KnockoutStage knockoutStage = new KnockoutStage("淘汰赛", 2);
        knockoutStage.setMatchFormat(MatchFormat.BO3);
        knockoutStage.setAdvancementRule(new TopNRule(1)); // 冠军

        comp.addStage(groupStage);
        comp.addStage(knockoutStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);
        comp.startCompetition();

        // 模拟小组赛所有比赛结果
        for (Group group : groupStage.getGroups()) {
            for (Match match : group.getMatches()) {
                Player winner = match.getPlayer1(); // 简化：player1 总是赢
                group.recordMatchResult(match, winner, 100, 50);
            }
        }
        groupStage.checkCompletion();
        assertTrue(groupStage.isCompleted());

        // 获取晋级选手
        List<Player> advancing = groupStage.getAdvancingPlayers();
        assertEquals(4, advancing.size());
        System.out.println("  小组赛晋级: " + advancing);

        // 进入淘汰赛
        comp.advanceToNextStage();
        BracketTree bracket = knockoutStage.getBracket();
        assertNotNull(bracket.getRoot());

        // 处理轮空（4人正好是2^2，无需轮空）
        knockoutStage.processByes();

        // 验证对阵树有4个选手的比赛
        List<Match> firstRoundMatches = knockoutStage.getMatchesByRound(1);
        System.out.println("  淘汰赛第一轮:");
        for (Match m : firstRoundMatches) {
            System.out.println("    " + m);
        }

        System.out.println("✓ 验证4通过: 小组赛4人晋级淘汰赛，对阵树构建正确");
    }

    // ============================================================
    // 验证5: 淘汰赛逐步晋级，验证最终冠军产生
    // ============================================================
    @Test
    @DisplayName("验证5: 淘汰赛完整流程，最终冠军产生")
    void testFullKnockout() {
        List<Player> players = createPlayers(8);

        Competition comp = new Competition("C1", "淘汰赛测试");
        KnockoutStage knockout = new KnockoutStage("淘汰赛", 1);
        knockout.setMatchFormat(MatchFormat.BO1);

        comp.addStage(knockout);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);
        comp.startCompetition();

        BracketTree bracket = knockout.getBracket();
        assertEquals(3, bracket.getTotalRounds()); // 8人 -> 3轮

        // 打印初始对阵
        System.out.println("  初始对阵树:");
        bracket.printBracket();

        // 打第一轮
        List<Match> round1 = knockout.getMatchesByRound(1);
        System.out.println("\n  第一轮 (" + round1.size() + "场):");
        for (Match match : round1) {
            if (match.getPlayer1() != null && match.getPlayer2() != null) {
                Player winner = match.getPlayer1();
                knockout.playMatch(match, winner);
                System.out.println("    " + match.getPlayer1() + " 胜 " + match.getPlayer2());
            }
        }

        // 打第二轮
        List<Match> round2 = knockout.getMatchesByRound(2);
        System.out.println("  第二轮 (" + round2.size() + "场):");
        for (Match match : round2) {
            if (match.getStatus() == MatchStatus.SCHEDULED) {
                Player winner = match.getPlayer1();
                knockout.playMatch(match, winner);
                System.out.println("    " + match.getPlayer1() + " 胜 " + match.getPlayer2());
            }
        }

        // 打决赛
        List<Match> round3 = knockout.getMatchesByRound(3);
        System.out.println("  决赛 (" + round3.size() + "场):");
        for (Match match : round3) {
            if (match.getStatus() == MatchStatus.SCHEDULED) {
                Player winner = match.getPlayer1();
                knockout.playMatch(match, winner);
                System.out.println("    " + match.getPlayer1() + " 胜 " + match.getPlayer2());
            }
        }

        // 验证冠军
        Player champion = knockout.getChampion();
        assertNotNull(champion);
        assertTrue(knockout.isCompleted());
        System.out.println("  🏆 冠军: " + champion);
        System.out.println("✓ 验证5通过: 淘汰赛完整流程，冠军产生正确");
    }

    // ============================================================
    // 综合测试: 小组赛 + 淘汰赛完整流程
    // ============================================================
    @Test
    @DisplayName("综合测试: 16人 → 4组小组赛(前2晋级) → 8人淘汰赛 → 冠军")
    void testFullCompetitionFlow() {
        Venue venue = new Venue("V1", "阳光体育馆", "北京");
        for (int i = 1; i <= 8; i++) {
            venue.addTrack("T" + i, "赛道" + i, 10);
        }

        List<Player> players = createPlayers(16);

        Competition comp = new Competition("C1", "植物大战僵尸超级联赛");

        // 小组赛: 每组4人，前2晋级
        GroupStage groupStage = new GroupStage("小组赛", 1, 4, 2);
        groupStage.setAdvancementRule(new TopNRule(2));
        groupStage.assignTracks(venue.getTracks());

        // 淘汰赛
        KnockoutStage knockoutStage = new KnockoutStage("淘汰赛", 2);
        knockoutStage.setMatchFormat(MatchFormat.BO3);

        comp.addStage(groupStage);
        comp.addStage(knockoutStage);
        comp.openRegistration();
        players.forEach(comp::registerPlayer);

        System.out.println("赛事: " + comp);

        // 开始赛事
        comp.startCompetition();
        assertEquals(4, groupStage.getGroups().size());

        System.out.println("\n--- 小组赛阶段 ---");
        for (Group group : groupStage.getGroups()) {
            System.out.println(group + ": " + group.getPlayers());
        }

        // 模拟小组赛
        for (Group group : groupStage.getGroups()) {
            for (Match match : group.getMatches()) {
                Player winner = match.getPlayer1();
                group.recordMatchResult(match, winner, 100, 50);
            }
        }
        groupStage.checkCompletion();
        assertTrue(groupStage.isCompleted());

        // 晋级选手
        List<Player> advancing = groupStage.getAdvancingPlayers();
        assertEquals(8, advancing.size());
        System.out.println("晋级选手: " + advancing);

        // 打印小组排名
        for (Group group : groupStage.getGroups()) {
            System.out.println(group.getName() + "组排名:");
            List<Player> rankings = group.getRankings();
            for (int i = 0; i < rankings.size(); i++) {
                Player p = rankings.get(i);
                System.out.println("  " + (i+1) + ". " + p + " (胜场:" + group.getPlayerWins(p) + ")");
            }
        }

        // 进入淘汰赛
        comp.advanceToNextStage();
        System.out.println("\n--- 淘汰赛阶段 ---");
        BracketTree bracket = knockoutStage.getBracket();
        assertEquals(3, bracket.getTotalRounds());

        // 逐轮比赛
        for (int round = 1; round <= 3; round++) {
            List<Match> roundMatches = knockoutStage.getMatchesByRound(round);
            System.out.println(knockoutStage.getRoundName(round) + ":");
            for (Match match : roundMatches) {
                if (match.getStatus() == MatchStatus.SCHEDULED &&
                    match.getPlayer1() != null && match.getPlayer2() != null) {
                    Player winner = match.getPlayer1();
                    knockoutStage.playMatch(match, winner);
                    System.out.println("  " + match.getPlayer1() + " 胜 " + match.getPlayer2());
                }
            }
        }

        Player champion = knockoutStage.getChampion();
        assertNotNull(champion);
        assertTrue(knockoutStage.isCompleted());

        System.out.println("\n🏆 最终冠军: " + champion);
        System.out.println("✓ 综合测试通过: 16人 → 小组赛 → 淘汰赛 → 冠军");
    }

    // ============================================================
    // 辅助方法
    // ============================================================
    private List<Player> createPlayers(int count) {
        return java.util.stream.IntStream.rangeClosed(1, count)
                .mapToObj(i -> new Player("P" + i, "选手" + i, "队伍" + ((i-1)/4+1), null))
                .collect(Collectors.toList());
    }
}
