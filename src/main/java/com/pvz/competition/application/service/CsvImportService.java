package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.response.CsvImportResponse;
import com.pvz.competition.application.dto.response.ImportRowError;
import com.pvz.competition.application.dto.response.ImportedPlayerResult;
import com.pvz.competition.application.exception.CsvImportException;
import com.pvz.competition.domain.model.enums.RegistrationStatus;
import com.pvz.competition.domain.model.enums.TrackStatus;
import com.pvz.competition.infrastructure.persistence.entity.PlayerEntity;
import com.pvz.competition.infrastructure.persistence.entity.PlayerRegistrationEntity;
import com.pvz.competition.infrastructure.persistence.entity.TrackEntity;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRegistrationRepository;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRepository;
import com.pvz.competition.infrastructure.persistence.repository.TrackRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CsvImportService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int MAX_ROWS = 500;

    private final PlayerRepository playerRepository;
    private final TrackRepository trackRepository;
    private final PlayerRegistrationRepository registrationRepository;

    public CsvImportService(PlayerRepository playerRepository,
                            TrackRepository trackRepository,
                            PlayerRegistrationRepository registrationRepository) {
        this.playerRepository = playerRepository;
        this.trackRepository = trackRepository;
        this.registrationRepository = registrationRepository;
    }

    public CsvImportResponse importPlayersAndRegister(UUID trackId, MultipartFile file) {
        // 1. 验证文件
        validateFile(file);

        // 2. 加载赛道并验证
        TrackEntity track = trackRepository.findById(trackId)
                .orElseThrow(() -> new EntityNotFoundException("赛道不存在: " + trackId));
        if (track.getStatus() != TrackStatus.ACTIVE) {
            throw new CsvImportException("赛道当前不可报名");
        }

        // 3. 计算剩余容量
        long currentRegs = registrationRepository.countByTrackIdAndStatusNot(trackId, RegistrationStatus.CANCELLED);
        long remainingCapacity = track.getCapacity() - currentRegs;

        // 4. 解析并处理
        List<ImportedPlayerResult> imported = new ArrayList<>();
        List<ImportRowError> errors = new ArrayList<>();
        int successCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // 跳过空行
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                // 去除 UTF-8 BOM
                if (firstLine) {
                    firstLine = false;
                    if (trimmed.startsWith("﻿")) {
                        trimmed = trimmed.substring(1);
                    }
                    // 跳过表头行
                    String[] cols = trimmed.split(",", -1);
                    if (cols.length > 0 && cols[0].trim().equalsIgnoreCase("name")) {
                        continue;
                    }
                }

                // 解析行
                String[] columns = trimmed.split(",", -1);
                String name = columns.length > 0 ? columns[0].trim() : "";
                String team = columns.length > 1 ? columns[1].trim() : null;
                String contact = columns.length > 2 ? columns[2].trim() : null;

                // 空值处理
                if (team != null && team.isEmpty()) team = null;
                if (contact != null && contact.isEmpty()) contact = null;

                // 验证
                if (name.isEmpty()) {
                    errors.add(new ImportRowError(lineNumber, trimmed, "姓名不能为空"));
                    continue;
                }
                if (name.length() > 255) {
                    errors.add(new ImportRowError(lineNumber, trimmed, "姓名长度超出限制"));
                    continue;
                }

                // 容量校验
                if (successCount >= remainingCapacity) {
                    errors.add(new ImportRowError(lineNumber, trimmed,
                            "赛道已满（容量: " + track.getCapacity() + "）"));
                    continue;
                }

                // 总行数限制
                int totalProcessed = imported.size() + errors.size();
                if (totalProcessed >= MAX_ROWS) {
                    errors.add(new ImportRowError(lineNumber, trimmed, "超过最大导入行数限制（" + MAX_ROWS + "行）"));
                    continue;
                }

                // 创建选手
                PlayerEntity player = new PlayerEntity();
                player.setName(name);
                player.setTeam(team);
                player.setContact(contact);
                player = playerRepository.save(player);

                // 创建报名记录
                PlayerRegistrationEntity registration = new PlayerRegistrationEntity();
                registration.setPlayer(player);
                registration.setTrack(track);
                registration = registrationRepository.save(registration);

                imported.add(new ImportedPlayerResult(
                        lineNumber, player.getId(), player.getName(),
                        player.getTeam(), registration.getId()));
                successCount++;
            }

        } catch (CsvImportException | EntityNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new CsvImportException("CSV 解析失败: " + e.getMessage());
        }

        int totalRows = imported.size() + errors.size();
        return new CsvImportResponse(totalRows, successCount, errors.size(), imported, errors);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CsvImportException("CSV 文件为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new CsvImportException("文件大小超出限制（最大 5MB）");
        }
        String filename = file.getOriginalFilename();
        if (filename != null && !filename.toLowerCase().endsWith(".csv")) {
            throw new CsvImportException("仅支持 CSV 格式文件");
        }
    }
}
