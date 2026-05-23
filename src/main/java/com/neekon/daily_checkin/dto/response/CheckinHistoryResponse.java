package com.neekon.daily_checkin.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.neekon.daily_checkin.entity.CheckinHistory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinHistoryResponse {

    private Long id;
    private Long userId;
    private LocalDate checkinDate;
    private int dayInStreak;
    private int pointsEarned;
    private LocalDateTime createdAt;

    public static CheckinHistoryResponse from(CheckinHistory history) {
        return CheckinHistoryResponse.builder()
                .id(history.getId())
                .userId(history.getUserId())
                .checkinDate(history.getCheckinDate())
                .dayInStreak(history.getDayInStreak())
                .pointsEarned(history.getPointsEarned())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
