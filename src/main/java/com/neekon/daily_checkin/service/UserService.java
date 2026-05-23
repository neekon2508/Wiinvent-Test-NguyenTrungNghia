package com.neekon.daily_checkin.service;

import com.neekon.daily_checkin.dto.request.CreateUserRequest;
import com.neekon.daily_checkin.dto.request.DeductPointsRequest;
import com.neekon.daily_checkin.dto.response.UserProfileResponse;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

public interface UserService {

    UserProfileResponse createUser(CreateUserRequest request);

    UserProfileResponse getUserProfile(Long userId);

    UserProfileResponse deductPoints(Long userId, DeductPointsRequest request);
}
