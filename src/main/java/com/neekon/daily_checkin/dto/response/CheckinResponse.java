package com.neekon.daily_checkin.dto.response;

import java.time.LocalDate;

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
public class CheckinResponse {

    private Long userId;

    /** Ngày điểm danh */
    private LocalDate checkinDate;

    /** Ngày thứ mấy trong chuỗi tháng này (1–7) */
    private int dayInStreak;

    /** Số điểm Lotus+ vừa nhận được */
    private int pointsEarned;

    /** Tổng điểm sau khi cộng thưởng */
    private Long totalPoints;

    /** Thông báo chúc mừng */
    private String message;
}
