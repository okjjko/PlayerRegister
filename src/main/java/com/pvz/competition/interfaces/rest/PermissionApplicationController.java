package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.ActivateRequest;
import com.pvz.competition.application.dto.request.ReviewApplicationRequest;
import com.pvz.competition.application.dto.request.SubmitApplicationRequest;
import com.pvz.competition.application.dto.response.ApplicationResponse;
import com.pvz.competition.application.dto.response.UserResponse;
import com.pvz.competition.application.service.PermissionApplicationService;
import com.pvz.competition.application.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PermissionApplicationController {

    private final PermissionApplicationService applicationService;
    private final UserService userService;

    public PermissionApplicationController(PermissionApplicationService applicationService,
                                           UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    // === 申请相关 ===

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse submitApplication(@Valid @RequestBody SubmitApplicationRequest request) {
        return applicationService.submit(request);
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse getApplication(@PathVariable UUID id) {
        return applicationService.getById(id);
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> listApplications(
            @RequestParam(required = false) String status) {
        if ("pending".equalsIgnoreCase(status)) {
            return applicationService.listPending();
        }
        return applicationService.listAll();
    }

    @PostMapping("/applications/{id}/review")
    public ApplicationResponse reviewApplication(@PathVariable UUID id,
                                                  @Valid @RequestBody ReviewApplicationRequest request,
                                                  @RequestHeader("X-Credential") String credential) {
        UserResponse reviewer = userService.findByCredential(credential);
        if (reviewer == null || !"ADMIN".equals(reviewer.role())) {
            throw new IllegalArgumentException("需要管理员权限");
        }
        return applicationService.review(id, request, reviewer.id());
    }

    // === 认证相关 ===

    @PostMapping("/auth/activate")
    public UserResponse activate(@Valid @RequestBody ActivateRequest request) {
        return userService.activate(request.credential(), request.displayName());
    }

    @PostMapping("/auth/login")
    public UserResponse login(@RequestBody java.util.Map<String, String> body) {
        String credential = body.get("credential");
        if (credential == null || credential.isBlank()) {
            throw new IllegalArgumentException("凭证不能为空");
        }
        return userService.login(credential);
    }
}
