package com.neekon.daily_checkin.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String username;
    private String displayName;
    private String avatarUrl;

    /** Tổng điểm Lotus+ hiện có */
    @Builder.Default
    private Long totalPoints = 0L;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
