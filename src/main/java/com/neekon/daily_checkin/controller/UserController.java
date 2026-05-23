package com.neekon.daily_checkin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.neekon.daily_checkin.common.constant.CommonConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;
import com.neekon.daily_checkin.common.model.CommonResponseVO;
import com.neekon.daily_checkin.dto.request.CreateUserRequest;
import com.neekon.daily_checkin.dto.request.DeductPointsRequest;
import com.neekon.daily_checkin.dto.response.UserProfileResponse;
import com.neekon.daily_checkin.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "API quản lý người dùng")
public class UserController {

        private final UserService userService;

        /**
         * API 1: Tạo người dùng mới
         * POST /api/v1/users
         */
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        @Operation(summary = "Tạo người dùng mới", description = "Tạo một tài khoản người dùng mới với username duy nhất")
        public ResponseEntity<CommonResponseVO<UserProfileResponse>> createUser(
                        @Valid @RequestBody CreateUserRequest request) {
                UserProfileResponse profile = userService.createUser(request);
                return ResponseEntity.ok(
                                CommonResponseVO.<UserProfileResponse>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(profile)
                                                .build());
        }

        /**
         * API 2: Lấy profile người dùng
         * GET /api/v1/users/{userId}
         */
        @GetMapping("/{userId}")
        @Operation(summary = "Lấy profile người dùng", description = "Lấy thông tin người dùng theo ID. Kết quả được cache trong Redis 30 phút.")
        public ResponseEntity<CommonResponseVO<UserProfileResponse>> getUserProfile(
                        @Parameter(description = "ID người dùng") @PathVariable Long userId) {
                return ResponseEntity.ok(
                                CommonResponseVO.<UserProfileResponse>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(userService.getUserProfile(userId))
                                                .build());

        }

        /**
         * API 6: Trừ điểm Lotus+
         * POST /api/v1/users/{userId}/points/deduct
         */
        @PostMapping("/{userId}/points/deduct")
        @Operation(summary = "Trừ điểm Lotus+", description = "Trừ điểm của người dùng. Dùng Pessimistic Lock để tránh race condition.")
        public ResponseEntity<CommonResponseVO<UserProfileResponse>> deductPoints(
                        @Parameter(description = "ID người dùng") @PathVariable Long userId,
                        @Valid @RequestBody DeductPointsRequest request) {
                UserProfileResponse profile = userService.deductPoints(userId, request);
                return ResponseEntity.ok(
                                CommonResponseVO.<UserProfileResponse>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(profile)
                                                .build());
        }
}
