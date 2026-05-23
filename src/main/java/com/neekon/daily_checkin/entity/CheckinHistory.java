package com.neekon.daily_checkin.entity;

import java.time.LocalDate;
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
public class CheckinHistory {

    private Long id;

    /** ID người dùng thực hiện điểm danh */
    private Long userId;

    /** Ngày điểm danh */
    private LocalDate checkinDate;

    /**
     * Ngày thứ mấy trong chuỗi điểm danh của tháng (1–7).
     * Xác định mức điểm thưởng tương ứng.
     */
    private Integer dayInStreak;

    /** Số điểm Lotus+ nhận được từ lần điểm danh này */
    private Integer pointsEarned;

    private LocalDateTime createdAt;
}
