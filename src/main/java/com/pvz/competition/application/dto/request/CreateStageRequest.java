package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateStageRequest(
        @NotBlank String name,
        @Min(1) int order,
        @NotBlank String stageType, // GROUP, KNOCKOUT, SWISS, ROUND_ROBIN

        // 小组赛参数
        Integer playersPerGroup,
        Integer tracksPerGroup,
        String assignmentStrategy, // RANDOM, SNAKE, SEEDED, MANUAL

        // 淘汰赛参数
        String matchFormat, // BO1, BO3, BO5

        // 瑞士轮参数
        Integer totalRounds,

        // 循环赛参数
        Integer rounds,

        // 晋级规则
        String advancementRuleType, // TOP_N, SCORE_THRESHOLD, BEST_THIRD_PLACES
        String advancementRuleConfig // JSON 配置
) {}
