package com.queueless.user.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.queueless.user.dto.UserResponse;
import com.queueless.user.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getPlatformRole(),
                user.getStatus(),
                toUtcInstant(user.getCreatedAt()),
                toUtcInstant(user.getUpdatedAt())
        );
    }

    private static Instant toUtcInstant(
            LocalDateTime dateTime) {

        if (dateTime == null) {
            return null;
        }

        return dateTime.toInstant(ZoneOffset.UTC);
    }
}