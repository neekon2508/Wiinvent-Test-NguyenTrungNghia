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
public class CheckinDayStatus {

    /** Ngày thứ mấy trong chu kỳ tháng (1–7) */
    private int dayNumber;

    /** Số điểm thưởng sẽ nhận được (1, 2, 3, 5, 8, 13, 21) */
    private int pointsReward;

    /** Trạng thái của ô điểm danh này */
    private DayStatus status;

    /** Ngày thực tế đã điểm danh (null nếu chưa hoàn thành) */
    private LocalDate checkinDate;

    public enum DayStatus {
        /** Đã điểm danh thành công */
        COMPLETED,
        /** Đây là ngày tiếp theo cần điểm danh */
        CURRENT,
        /** Chưa đến lượt */
        PENDING
    }
}