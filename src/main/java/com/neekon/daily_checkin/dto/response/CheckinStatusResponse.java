package com.neekon.daily_checkin.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

/**
 * Trạng thái điểm danh tổng quan của người dùng trong tháng hiện tại.
 * Dùng để render màn hình điểm danh với 3 trạng thái button:
 * 1. "ĐIỂM DANH" – trong khung giờ, chưa điểm hôm nay
 * 2. "ĐÃ ĐIỂM DANH" – đã điểm hôm nay
 * 3. "Khung giờ điểm danh: 9h-11h và 19h-21h" – ngoài khung giờ
 */

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinStatusResponse {

    /** Tháng hiện tại, format: "2026-05" */
    private String currentMonth;

    /** Số lần đã điểm danh trong tháng này */
    private int totalCheckinThisMonth;

    /** Số lần tối đa có thể điểm danh trong tháng */
    private int maxCheckinPerMonth;

    /** Người dùng đã điểm danh hôm nay chưa */
    private boolean alreadyCheckedInToday;

    /** Hiện tại có đang trong khung giờ điểm danh không */
    private boolean withinTimeWindow;

    /**
     * Có thể điểm danh ngay bây giờ không.
     * true khi: trong khung giờ VÀ chưa điểm hôm nay VÀ chưa đủ 7 lần/tháng
     */
    private boolean canCheckinNow;

    /** Thông báo hiển thị cho người dùng */
    private String displayMessage;

    /** Danh sách 7 ô điểm danh trong tháng */
    private List<CheckinDayStatus> days;
}
