package com.neekon.daily_checkin.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.neekon.daily_checkin.common.constant.CheckinConstants;
import com.neekon.daily_checkin.common.constant.MessageConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;
import com.neekon.daily_checkin.common.exception.BusinessException;
import com.neekon.daily_checkin.common.model.PaginationResponseVO;
import com.neekon.daily_checkin.common.util.TimeUtil;
import com.neekon.daily_checkin.dto.request.CheckinHistoryRequest;
import com.neekon.daily_checkin.dto.response.CheckinDayStatus;
import com.neekon.daily_checkin.dto.response.CheckinDayStatus.DayStatus;
import com.neekon.daily_checkin.dto.response.CheckinHistoryResponse;
import com.neekon.daily_checkin.dto.response.CheckinResponse;
import com.neekon.daily_checkin.dto.response.CheckinStatusResponse;
import com.neekon.daily_checkin.entity.CheckinHistory;
import com.neekon.daily_checkin.processor.CheckinProcessor;
import com.neekon.daily_checkin.repository.CheckinHistoryRepository;
import com.neekon.daily_checkin.repository.UserRepository;
import com.neekon.daily_checkin.service.CheckinService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final RedissonClient redissonClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserRepository userRepository;
    private final CheckinHistoryRepository checkinHistoryRepository;
    private final CheckinProcessor checkinProcessor;
    private final TimeUtil timeUtil;

    /**
     * Thực hiện điểm danh với distributed lock.
     *
     * Luồng:
     * 1. Validate khung giờ 9h-11h / 19h-21h
     * 2. Verify user tồn tại (fail fast)
     * 3. Redis fast-check: đã điểm danh hôm nay chưa
     * 4. Acquire Redisson RLock (wait 5s, lease 30s)
     * 5. CheckinProcessor.execute() → @Transactional → TX commit
     * 6. Release lock (transaction đã commit trước khi lock release)
     */
    @Override
    public CheckinResponse checkin(Long userId) {
        if (!timeUtil.isWithinCheckinWindow()) {
            throw new BusinessException(MessageConstants.OUTSIDE_CHECKIN_WINDOW,
                    StatusCodeConstants.OUTSIDE_CHECKIN_WINDOW);
        }

        if (!userRepository.existsById(userId)) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }

        LocalDate today = timeUtil.today();

        // Redis fast-check – tránh acquire lock không cần thiết khi đã điểm danh rồi
        String todayKey = String.format(CheckinConstants.REDIS_KEY_CHECKIN_TODAY, userId, today);
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(todayKey))) {
            throw new BusinessException(MessageConstants.ALREADY_CHECKED_IN_TODAY,
                    StatusCodeConstants.ALREADY_CHECKED_IN_TODAY);
        }

        // Acquire distributed lock để đảm bảo chỉ 1 request được xử lý tại một thời
        // điểm
        String lockKey = String.format(CheckinConstants.REDIS_KEY_LOCK_CHECKIN, userId);
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(
                    CheckinConstants.REDIS_LOCK_WAIT_SECONDS,
                    CheckinConstants.REDIS_LOCK_LEASE_SECONDS,
                    TimeUnit.SECONDS);

            if (!acquired) {
                log.warn("Không thể acquire lock: userId={}", userId);
                throw new BusinessException(MessageConstants.CHECKIN_LOCK_FAILED,
                        StatusCodeConstants.CHECKIN_LOCK_FAILED);
            }

            // Delegate sang CheckinProcessor để @Transactional hoạt động qua Spring AOP
            // proxy
            return checkinProcessor.execute(userId, today);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(MessageConstants.CHECKIN_LOCK_FAILED, StatusCodeConstants.CHECKIN_LOCK_FAILED);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Release lock: userId={}", userId);
            }
        }
    }

    /**
     * Lấy trạng thái điểm danh tháng hiện tại.
     * Dùng MyBatis để truy vấn lịch sử trong tháng, sau đó build 7 ô UI.
     */
    @Override
    @Transactional(readOnly = true)
    public CheckinStatusResponse getCheckinStatus(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }

        LocalDate today = timeUtil.today();

        // Lấy lịch sử điểm danh trong tháng, sắp theo ngày tăng dần
        List<CheckinHistory> monthlyHistory = checkinHistoryRepository
                .findByUserIdAndDateRangeOrderByDateAsc(
                        userId,
                        timeUtil.firstDayOfCurrentMonth(),
                        timeUtil.lastDayOfCurrentMonth());

        int totalCheckedIn = monthlyHistory.size();

        // Map dayInStreak → ngày điểm danh thực tế (để hiển thị trong ô)
        Map<Integer, LocalDate> streakToDate = monthlyHistory.stream()
                .collect(Collectors.toMap(CheckinHistory::getDayInStreak, CheckinHistory::getCheckinDate));

        List<CheckinDayStatus> days = buildDayStatuses(totalCheckedIn, streakToDate);

        boolean alreadyCheckedInToday = isCheckedInToday(userId, today, monthlyHistory);
        boolean withinWindow = timeUtil.isWithinCheckinWindow();
        boolean canCheckinNow = withinWindow
                && !alreadyCheckedInToday
                && totalCheckedIn < CheckinConstants.MAX_CHECKIN_PER_MONTH;

        return CheckinStatusResponse.builder()
                .currentMonth(timeUtil.currentMonthFormatted())
                .totalCheckinThisMonth(totalCheckedIn)
                .maxCheckinPerMonth(CheckinConstants.MAX_CHECKIN_PER_MONTH)
                .alreadyCheckedInToday(alreadyCheckedInToday)
                .withinTimeWindow(withinWindow)
                .canCheckinNow(canCheckinNow)
                .displayMessage(buildDisplayMessage(alreadyCheckedInToday, withinWindow, totalCheckedIn))
                .days(days)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponseVO<CheckinHistoryResponse> getCheckinHistory(CheckinHistoryRequest condition) {
        if (!userRepository.existsById(condition.getUserId())) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }
        // Bước 1: đếm tổng — luôn cần cho pagination UI (tổng trang, disabled nút Next)
        int totalCount = checkinHistoryRepository.countByUserId(condition.getUserId());

        // Bước 2: lấy đúng slice theo start + pageSize
        List<CheckinHistory> slice = checkinHistoryRepository.findByUserIdOrderByDateDescPaginated(
                condition.getUserId(),
                condition.getStart(),
                condition.getPageSize());

        // Bước 3: map entity → DTO
        List<CheckinHistoryResponse> content = slice.stream()
                .map(CheckinHistoryResponse::from)
                .collect(Collectors.toList());

        return PaginationResponseVO.<CheckinHistoryResponse>builder()
                .totalCount(totalCount)
                .list(content)
                .build();

    }

    // ============================== Private helpers ==============================

    private List<CheckinDayStatus> buildDayStatuses(int totalCheckedIn,
            Map<Integer, LocalDate> streakToDate) {
        List<CheckinDayStatus> days = new ArrayList<>();
        for (int day = 1; day <= CheckinConstants.MAX_CHECKIN_PER_MONTH; day++) {
            DayStatus status;
            if (day <= totalCheckedIn) {
                status = DayStatus.COMPLETED;
            } else if (day == totalCheckedIn + 1) {
                status = DayStatus.CURRENT;
            } else {
                status = DayStatus.PENDING;
            }

            days.add(CheckinDayStatus.builder()
                    .dayNumber(day)
                    .pointsReward(CheckinConstants.POINTS_PER_DAY[day - 1])
                    .status(status)
                    .checkinDate(streakToDate.get(day))
                    .build());
        }
        return days;
    }

    private boolean isCheckedInToday(Long userId, LocalDate today, List<CheckinHistory> history) {
        // Ưu tiên Redis (nhanh hơn)
        String key = String.format(CheckinConstants.REDIS_KEY_CHECKIN_TODAY, userId, today);
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
            return true;
        }
        // Fallback: kiểm tra trong dữ liệu đã load từ DB
        return history.stream().anyMatch(h -> today.equals(h.getCheckinDate()));
    }

    private String buildDisplayMessage(boolean checkedIn, boolean withinWindow, int totalCheckedIn) {
        if (totalCheckedIn >= CheckinConstants.MAX_CHECKIN_PER_MONTH) {
            return MessageConstants.MONTHLY_CHECKIN_LIMIT_REACHED;
        }
        if (checkedIn) {
            return MessageConstants.ALREADY_CHECKED_IN_TODAY;
        }
        if (!withinWindow) {
            return MessageConstants.OUTSIDE_CHECKIN_WINDOW;
        }
        return "Click CHECK IN to receive Lotus reward points!";
    }
}