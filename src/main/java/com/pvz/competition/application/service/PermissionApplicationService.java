package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.request.ReviewApplicationRequest;
import com.pvz.competition.application.dto.request.SubmitApplicationRequest;
import com.pvz.competition.application.dto.response.ApplicationResponse;
import com.pvz.competition.domain.model.enums.ApplicationStatus;
import com.pvz.competition.domain.model.enums.UserRole;
import com.pvz.competition.infrastructure.persistence.entity.PermissionApplicationEntity;
import com.pvz.competition.infrastructure.persistence.entity.UserEntity;
import com.pvz.competition.infrastructure.persistence.repository.PermissionApplicationRepository;
import com.pvz.competition.infrastructure.persistence.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PermissionApplicationService {

    private final PermissionApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final SecureRandom random = new SecureRandom();

    public PermissionApplicationService(PermissionApplicationRepository applicationRepository,
                                        UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    public ApplicationResponse submit(SubmitApplicationRequest request) {
        PermissionApplicationEntity entity = new PermissionApplicationEntity();
        entity.setReason(request.reason());
        entity.setContact(request.contact());
        entity = applicationRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getById(UUID id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> listAll() {
        return applicationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> listPending() {
        return applicationRepository.findByStatus(ApplicationStatus.PENDING).stream()
                .map(this::toResponse)
                .toList();
    }

    public ApplicationResponse review(UUID id, ReviewApplicationRequest request, UUID reviewerId) {
        PermissionApplicationEntity app = findOrThrow(id);

        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("该申请已被处理");
        }

        // 验证审批者身份
        UserEntity reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new EntityNotFoundException("审批者不存在"));
        if (reviewer.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("无审批权限");
        }

        if (request.approved()) {
            app.setStatus(ApplicationStatus.APPROVED);
            app.setCredential(generateCredential());
        } else {
            app.setStatus(ApplicationStatus.REJECTED);
        }

        app.setReviewNote(request.reviewNote());
        app.setReviewedBy(reviewerId);
        app.setReviewedAt(LocalDateTime.now());

        // 批准时创建组织者用户
        if (request.approved()) {
            UserEntity organizer = new UserEntity();
            organizer.setRole(UserRole.ORGANIZER);
            organizer.setCredential(app.getCredential());
            userRepository.save(organizer);
        }

        app = applicationRepository.save(app);
        return toResponse(app);
    }

    private PermissionApplicationEntity findOrThrow(UUID id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("申请不存在: " + id));
    }

    private String generateCredential() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        StringBuilder sb = new StringBuilder("ORG-");
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private ApplicationResponse toResponse(PermissionApplicationEntity entity) {
        return new ApplicationResponse(
                entity.getId(),
                entity.getReason(),
                entity.getContact(),
                entity.getStatus().name(),
                entity.getCredential(),
                entity.getReviewNote(),
                entity.getReviewedBy(),
                entity.getReviewedAt(),
                entity.getCreatedAt()
        );
    }
}
