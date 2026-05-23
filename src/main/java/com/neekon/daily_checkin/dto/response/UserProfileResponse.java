package com.neekon.daily_checkin.dto.response;

import java.time.LocalDateTime;

import com.neekon.daily_checkin.entity.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

/**
 * Thông tin profile người dùng trả về cho client.
 * Bao gồm avatar, tên hiển thị và tổng điểm Lotus+.
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileResponse {

    private Long id;
    private String username;
    private String displayName;
    private String avatarUrl;

    /** Tổng điểm Lotus+ hiện tại của người dùng */
    private Long totalPoints;

    /** Hiển thị theo format "4.456 Lotus+" trên UI */
    private String totalPointsDisplay;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .totalPoints(user.getTotalPoints())
                .totalPointsDisplay(formatPoints(user.getTotalPoints()) + " Lotus+")
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /** Format số điểm theo kiểu "4.456" (dấu chấm làm phân cách hàng nghìn) */
    private static String formatPoints(Long points) {
        if (points == null)
            return "0";
        return String.format("%,d", points).replace(',', '.');
    }
}