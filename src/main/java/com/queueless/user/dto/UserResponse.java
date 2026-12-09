package com.queueless.user.dto;

import java.time.Instant;

import com.queueless.user.enums.PlatformRole;
import com.queueless.user.enums.UserStatus;

public record UserResponse(

        Long id,

        String name,

        String email,

        String phone,

        PlatformRole platformRole,

        UserStatus status,

        Instant createdAt,

        Instant updatedAt

) {
}