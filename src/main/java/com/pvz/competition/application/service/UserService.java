package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.response.UserResponse;
import com.pvz.competition.domain.model.enums.UserRole;
import com.pvz.competition.infrastructure.persistence.entity.UserEntity;
import com.pvz.competition.infrastructure.persistence.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse findByCredential(String credential) {
        return userRepository.findByCredential(credential)
                .map(this::toResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public UserEntity findEntityByCredential(String credential) {
        return userRepository.findByCredential(credential).orElse(null);
    }

    @Transactional(readOnly = true)
    public UserEntity findOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在: " + id));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return toResponse(findOrThrow(id));
    }

    public UserResponse activate(String credential, String displayName) {
        UserEntity user = userRepository.findByCredential(credential)
                .orElseThrow(() -> new IllegalArgumentException("无效的凭证"));

        if (user.getRole() != UserRole.ORGANIZER) {
            throw new IllegalStateException("该凭证已被使用或无权激活");
        }
        if (user.getDisplayName() != null) {
            throw new IllegalStateException("该账号已激活");
        }

        user.setDisplayName(displayName);
        user = userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse login(String credential) {
        UserEntity user = userRepository.findByCredential(credential)
                .orElseThrow(() -> new IllegalArgumentException("无效的凭证"));

        if (user.getRole() == UserRole.ORGANIZER && user.getDisplayName() == null) {
            throw new IllegalStateException("账号未激活，请先激活");
        }

        return toResponse(user);
    }

    private UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getDisplayName(),
                entity.getRole().name()
        );
    }
}
