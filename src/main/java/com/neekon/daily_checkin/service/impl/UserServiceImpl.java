package com.neekon.daily_checkin.service.impl;

import java.time.LocalDateTime;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.neekon.daily_checkin.common.constant.CheckinConstants;
import com.neekon.daily_checkin.common.constant.MessageConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;
import com.neekon.daily_checkin.common.exception.BusinessException;
import com.neekon.daily_checkin.dto.request.CreateUserRequest;
import com.neekon.daily_checkin.dto.request.DeductPointsRequest;
import com.neekon.daily_checkin.dto.response.UserProfileResponse;
import com.neekon.daily_checkin.entity.User;
import com.neekon.daily_checkin.repository.UserRepository;
import com.neekon.daily_checkin.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserProfileResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(MessageConstants.USERNAME_ALREADY_EXISTS,
                    StatusCodeConstants.USERNAME_ALREADY_EXISTS);
        }

        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .username(request.getUsername())
                .displayName(request.getDisplayName())
                .avatarUrl(request.getAvatarUrl())
                .totalPoints(0L)
                .createdAt(now)
                .updatedAt(now)
                .build();

        userRepository.insert(user);
        log.info("Tạo người dùng mới: userId={}, username={}", user.getId(), user.getUsername());
        return UserProfileResponse.from(user);
    }

    /**
     * Lấy profile người dùng từ DB và cache vào Redis.
     * 
     * @Cacheable: lần đầu lấy từ DB, các lần sau lấy từ Redis cache (TTL 30 phút).
     *             Cache tự động evict bởi @CacheEvict trong deductPoints và
     *             CheckinProcessor.
     */
    @Override
    @Cacheable(value = CheckinConstants.CACHE_USER_PROFILES, key = "#userId")
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }
        log.debug("Lấy profile từ DB: userId={}", userId);
        return UserProfileResponse.from(user);
    }

    /**
     * Trừ điểm Lotus+ của người dùng.
     *
     * Cơ chế an toàn (chống race condition):
     * 1. findByIdForUpdate → SELECT ... FOR UPDATE: khóa hàng, các transaction khác
     * phải chờ
     * 2. Kiểm tra điểm trong Java (nhanh, tránh thêm một round-trip DB)
     * 3. deductPoints → UPDATE ... WHERE total_points >= points: bảo vệ tầng DB
     * 4. Nếu UPDATE trả về 0 row → điểm thay đổi concurrently → throw exception
     * 5. @CacheEvict → buộc lần sau load profile mới từ DB
     */
    @Override
    @Transactional
    @CacheEvict(value = CheckinConstants.CACHE_USER_PROFILES, key = "#userId")
    public UserProfileResponse deductPoints(Long userId, DeductPointsRequest request) {
        // Lấy user với row lock – các transaction khác cố gọi findByIdForUpdate cùng
        // userId sẽ block
        User user = userRepository.findByIdForUpdate(userId);
        if (user == null) {
            throw new BusinessException(MessageConstants.USER_NOT_FOUND, StatusCodeConstants.USER_NOT_FOUND);
        }

        if (user.getTotalPoints() < request.getPoints()) {
            throw new BusinessException(
                    MessageConstants.INSUFFICIENT_POINTS, StatusCodeConstants.INSUFFICIENT_POINTS);
        }

        int affected = userRepository.deductPoints(userId, request.getPoints(), LocalDateTime.now());
        if (affected == 0) {
            // Điểm bị thay đổi giữa lúc check và lúc UPDATE (trường hợp cực hiếm)
            throw new BusinessException(MessageConstants.INSUFFICIENT_POINTS, StatusCodeConstants.INSUFFICIENT_POINTS);
        }

        // Fetch lại để trả về điểm chính xác sau khi trừ
        User updatedUser = userRepository.findById(userId);
        log.info("Trừ điểm: userId={}, trừ={}, còn={}", userId, request.getPoints(), updatedUser.getTotalPoints());
        return UserProfileResponse.from(updatedUser);
    }
}
