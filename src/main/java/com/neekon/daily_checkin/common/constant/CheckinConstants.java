package com.neekon.daily_checkin.common.constant;

import java.time.ZoneId;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

public final class CheckinConstants {

    private CheckinConstants() {
    }

    /** Múi giờ Việt Nam */
    public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    /** Điểm thưởng theo ngày điểm danh trong tháng (index 0 = ngày 1) */
    public static final int[] POINTS_PER_DAY = { 1, 2, 3, 5, 8, 13, 21 };

    /** Số lần điểm danh tối đa trong một tháng */
    public static final int MAX_CHECKIN_PER_MONTH = 7;

    // ======================== Khung giờ điểm danh ========================
    /** Giờ bắt đầu khung sáng: 9h */
    public static final int MORNING_START_HOUR = 9;
    /** Giờ kết thúc khung sáng: 11h (không bao gồm) */
    public static final int MORNING_END_HOUR = 11;
    /** Giờ bắt đầu khung tối: 19h */
    public static final int EVENING_START_HOUR = 19;
    /** Giờ kết thúc khung tối: 21h (không bao gồm) */
    public static final int EVENING_END_HOUR = 21;

    // ======================== Redis key patterns ========================
    /** Key đánh dấu user đã điểm danh hôm nay: checkin:today:{userId}:{date} */
    public static final String REDIS_KEY_CHECKIN_TODAY = "checkin:today:%d:%s";

    /** Key distributed lock điểm danh: lock:checkin:{userId} */
    public static final String REDIS_KEY_LOCK_CHECKIN = "lock:checkin:%d";

    /** Key cache profile user: cache:user:profile:{userId} */
    public static final String REDIS_KEY_USER_PROFILE = "cache:user:profile:%d";

    // ======================== Redis TTL ========================
    /** Thời gian giữ lock tối đa: 30 giây */
    public static final long REDIS_LOCK_LEASE_SECONDS = 30;
    /** Thời gian chờ acquire lock tối đa: 5 giây */
    public static final long REDIS_LOCK_WAIT_SECONDS = 5;
    /** TTL cache user profile: 30 phút */
    public static final long REDIS_USER_CACHE_MINUTES = 30;

    // ======================== Cache name ========================
    public static final String CACHE_USER_PROFILES = "userProfiles";
}
