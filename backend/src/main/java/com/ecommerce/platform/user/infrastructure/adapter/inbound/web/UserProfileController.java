package com.ecommerce.platform.user.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.shared.infrastructure.security.UserPrincipal;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.ChangePasswordUseCase;
import com.ecommerce.platform.user.domain.port.inbound.GetUserProfileUseCase;
import com.ecommerce.platform.user.domain.port.inbound.UpdateUserProfileUseCase;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.ChangePasswordRequest;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.UpdateProfileRequest;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.UserProfileResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
public class UserProfileController {

    private final GetUserProfileUseCase getUserProfileUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    public UserProfileController(GetUserProfileUseCase getUserProfileUseCase,
                                 UpdateUserProfileUseCase updateUserProfileUseCase,
                                 ChangePasswordUseCase changePasswordUseCase) {
        this.getUserProfileUseCase = getUserProfileUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        UUID userId = UUID.fromString(principal.getId());
        User user = getUserProfileUseCase.getById(userId);
        UserProfileResponse response = UserProfileResponse.from(user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        UUID userId = UUID.fromString(principal.getId());
        User user = updateUserProfileUseCase.updateProfile(userId, request.firstName(), request.lastName());
        UserProfileResponse response = UserProfileResponse.from(user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        UUID userId = UUID.fromString(principal.getId());
        changePasswordUseCase.changePassword(userId, request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}
