package com.neekon.daily_checkin.processor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.neekon.daily_checkin.common.constant.CheckinConstants;
import com.neekon.daily_checkin.common.constant.MessageConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;
import com.neekon.daily_checkin.common.exception.BusinessException;
import com.neekon.daily_checkin.common.util.TimeUtil;
import com.neekon.daily_checkin.dto.response.CheckinResponse;
import com.neekon.daily_checkin.entity.CheckinHistory;
import com.neekon.daily_checkin.entity.User;
import com.neekon.daily_checkin.repository.CheckinHistoryRepository;
import com.neekon.daily_checkin.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckinProcessor {

    private final CheckinHistoryRepository chekinHistoryRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final CacheManager cacheManager;
    private final TimeUtil timeUtil;

    /**
     * Thực thi điểm danh trong một transaction MyBatis.
     * Method này được gọi sau khi CheckinServiceImpl đã acquire distributed lock.
     *
     * @param userId ID người dùng
     * @param today  Ngày hôm nay (giờ Việt Nam)
     * @return kết quả điểm danh
     */
    @Transactional
    public CheckinResponse execute(Long userId, LocalDate today) {
        // Double-check tầng DB: phòng trường hợp Redis miss (cache evict hoặc Redis
        // restart)
        if (chekinHistoryRepository.existsByUserIdAndCheckinDate(userId, today)) {
            throw new BusinessException(MessageConstants.ALREADY_CHECKED_IN_TODAY,
                    StatusCodeConstants.ALREADY_CHECKED_IN_TODAY);
        }

        // Kiểm tra đã đủ 7 lần điểm danh trong tháng chưa
        long monthlyCount = chekinHistoryRepository.countByUserIdAndDateRange(
                userId,
                timeUtil.firstDayOfCurrentMonth(),
                timeUtil.lastDayOfCurrentMonth());

        if (monthlyCount >= CheckinConstants.MAX_CHECKIN_PER_MONTH) {
            throw new BusinessException(MessageConstants.MONTHLY_CHECKIN_LIMIT_REACHED,
                    StatusCodeConstants.MONTHLY_CHECKIN_LIMIT_REACHED);
        }

        // Tính ngày trong chuỗi và điểm thưởng tương ứng
        int dayInStreak = (int) monthlyCount + 1;
        int pointsEarned = CheckinConstants.POINTS_PER_DAY[dayInStreak - 1];

        // Lấy user (existsById đã được check trước ở CheckinServiceImpl)
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }

        // INSERT lịch sử điểm danh
        LocalDateTime now = LocalDateTime.now();
        CheckinHistory history = CheckinHistory.builder()
                .userId(userId)
                .checkinDate(today)
                .dayInStreak(dayInStreak)
                .pointsEarned(pointsEarned)
                .createdAt(now)
                .build();
        chekinHistoryRepository.insert(history);

        // UPDATE tổng điểm bằng SQL nguyên tử: total_points = total_points + N
        userRepository.addPoints(userId, pointsEarned, now);

        long newTotalPoints = user.getTotalPoints() + pointsEarned;

        log.info("Điểm danh thành công: userId={}, ngày={}, streak={}, +{} điểm, tổng={}",
                userId, today, dayInStreak, pointsEarned, newTotalPoints);

        // Ghi Redis mark TRONG transaction (nếu transaction rollback, Redis key vẫn tồn
        // tại
        // nhưng DB không có record → double-check DB ở đầu method sẽ xử lý đúng)
        markCheckinInRedis(userId, today);

        // Xóa cache profile để lần sau API profile trả về điểm mới nhất
        evictUserProfileCache(userId);

        return CheckinResponse.builder()
                .userId(userId)
                .checkinDate(today)
                .dayInStreak(dayInStreak)
                .pointsEarned(pointsEarned)
                .totalPoints(newTotalPoints)
                .message(String.format("Điểm danh thành công! Bạn nhận được +%d Lotus+", pointsEarned))
                .build();
    }

    private void markCheckinInRedis(Long userId, LocalDate today) {
        try {
            String key = String.format(CheckinConstants.REDIS_KEY_CHECKIN_TODAY, userId, today);
            long ttlSeconds = timeUtil.secondsUntilMidnight();
            stringRedisTemplate.opsForValue().set(key, "1", ttlSeconds, TimeUnit.SECONDS);
            log.debug("Redis check-in flag: key={}, ttl={}s", key, ttlSeconds);
        } catch (Exception e) {
            // Redis lỗi không làm fail request – dữ liệu đã được lưu trong DB
            log.warn("Không thể ghi Redis flag: userId={}, err={}", userId, e.getMessage());
        }
    }

    private void evictUserProfileCache(Long userId) {
        try {
            var cache = cacheManager.getCache(CheckinConstants.CACHE_USER_PROFILES);
            if (cache != null) {
                cache.evict(userId);
            }
        } catch (Exception e) {
            log.warn("Không thể evict cache: userId={}", userId, e);
        }
    }
}
