package com.neekon.daily_checkin.common.util;

import org.springframework.stereotype.Component;

import com.neekon.daily_checkin.common.constant.CheckinConstants;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Component
public class TimeUtil {

    /**
     * Kiểm tra thời điểm hiện tại có nằm trong khung giờ điểm danh không.
     * Khung giờ hợp lệ: 9h–11h (morning) hoặc 19h–21h (evening) giờ Việt Nam.
     *
     * @return true nếu đang trong khung giờ, false nếu ngoài khung giờ
     */
    public boolean isWithinCheckinWindow() {
        LocalTime now = LocalTime.now(CheckinConstants.VIETNAM_ZONE);
        return isMorningWindow(now) || isEveningWindow(now);
    }

    /**
     * Lấy ngày hiện tại theo giờ Việt Nam.
     */
    public LocalDate today() {
        return LocalDate.now(CheckinConstants.VIETNAM_ZONE);
    }

    /**
     * Lấy ngày đầu tiên của tháng hiện tại theo giờ Việt Nam.
     */
    public LocalDate firstDayOfCurrentMonth() {
        return YearMonth.now(CheckinConstants.VIETNAM_ZONE).atDay(1);
    }

    /**
     * Lấy ngày cuối cùng của tháng hiện tại theo giờ Việt Nam.
     */
    public LocalDate lastDayOfCurrentMonth() {
        return YearMonth.now(CheckinConstants.VIETNAM_ZONE).atEndOfMonth();
    }

    /**
     * Tính số giây còn lại đến 00:00:00 ngày hôm sau (giờ Việt Nam).
     * Dùng để set TTL cho Redis key điểm danh hôm nay.
     */
    public long secondsUntilMidnight() {
        LocalDateTime now = LocalDateTime.now(CheckinConstants.VIETNAM_ZONE);
        LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
        return Duration.between(now, midnight).getSeconds();
    }

    /**
     * Format tháng hiện tại dạng "yyyy-MM" để dùng làm key hoặc hiển thị.
     */
    public String currentMonthFormatted() {
        YearMonth ym = YearMonth.now(CheckinConstants.VIETNAM_ZONE);
        return ym.getYear() + "-" + String.format("%02d", ym.getMonthValue());
    }

    private boolean isMorningWindow(LocalTime time) {
        return !time.isBefore(LocalTime.of(CheckinConstants.MORNING_START_HOUR, 0))
                && time.isBefore(LocalTime.of(CheckinConstants.MORNING_END_HOUR, 0));
    }

    private boolean isEveningWindow(LocalTime time) {
        return !time.isBefore(LocalTime.of(CheckinConstants.EVENING_START_HOUR, 0))
                && time.isBefore(LocalTime.of(CheckinConstants.EVENING_END_HOUR, 0));
    }
}
