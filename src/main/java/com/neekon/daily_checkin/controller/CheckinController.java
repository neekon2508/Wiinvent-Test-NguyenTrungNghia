package com.neekon.daily_checkin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neekon.daily_checkin.common.constant.CommonConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;
import com.neekon.daily_checkin.common.model.CommonResponseVO;
import com.neekon.daily_checkin.common.model.PaginationResponseVO;
import com.neekon.daily_checkin.dto.request.CheckinHistoryRequest;
import com.neekon.daily_checkin.dto.response.CheckinHistoryResponse;
import com.neekon.daily_checkin.dto.response.CheckinResponse;
import com.neekon.daily_checkin.dto.response.CheckinStatusResponse;
import com.neekon.daily_checkin.service.CheckinService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@RestController
@RequestMapping("/api/v1/users/{userId}/checkin")
@RequiredArgsConstructor
@Tag(name = "Check-in", description = "API điểm danh hàng ngày – Gami-1")
public class CheckinController {

        private final CheckinService checkinService;

        /**
         * API 3: Trạng thái điểm danh tháng hiện tại
         * GET /api/v1/users/{userId}/checkin/status
         */
        @GetMapping("/status")
        @Operation(summary = "Lấy trạng thái điểm danh tháng hiện tại", description = """
                        Trả về 7 ô điểm danh và thông tin để client render đúng giao diện:
                        - `canCheckinNow=true` → hiển thị button **ĐIỂM DANH**
                        - `alreadyCheckedInToday=true` → hiển thị **ĐÃ ĐIỂM DANH** (disabled)
                        - `withinTimeWindow=false` → hiển thị **"Khung giờ điểm danh: 9h-11h và 19h-21h"**
                        """)
        public ResponseEntity<CommonResponseVO<CheckinStatusResponse>> getCheckinStatus(
                        @Parameter(description = "ID người dùng") @PathVariable Long userId) {
                return ResponseEntity.ok(
                                CommonResponseVO.<CheckinStatusResponse>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(checkinService.getCheckinStatus(userId))
                                                .build());
        }

        /**
         * API 4: Thực hiện điểm danh
         * POST /api/v1/users/{userId}/checkin
         */
        @PostMapping
        @Operation(summary = "Điểm danh", description = """
                        Thực hiện điểm danh cho người dùng.

                        **Yêu cầu:**
                        - Phải trong khung giờ 9h–11h hoặc 19h–21h (giờ Việt Nam)
                        - Chưa điểm danh hôm nay
                        - Chưa đủ 7 lần trong tháng

                        **Điểm thưởng:** +1 → +2 → +3 → +5 → +8 → +13 → +21

                        **Cơ chế bảo vệ:**
                        - Distributed Lock (Redisson): ngăn concurrent checkin
                        - Redis cache: fast-check trước khi vào DB
                        - MyBatis @Transactional: đảm bảo INSERT + UPDATE là nguyên tử
                        """)
        public ResponseEntity<CommonResponseVO<CheckinResponse>> checkin(
                        @Parameter(description = "ID người dùng") @PathVariable Long userId) {
                CheckinResponse response = checkinService.checkin(userId);
                return ResponseEntity.ok(
                                CommonResponseVO.<CheckinResponse>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(response)
                                                .build());
        }

        /**
         * API 5: Lịch sử điểm danh phân trang
         * GET /api/v1/users/{userId}/checkin/history?page=0&size=10
         */
        @GetMapping("/history")
        @Operation(summary = "Lấy lịch sử điểm danh")
        public ResponseEntity<CommonResponseVO<PaginationResponseVO<CheckinHistoryResponse>>> getCheckinHistory(
                        @Parameter(description = "ID người dùng") @PathVariable Long userId,
                        @Parameter(description = "Số trang (bắt đầu từ 0)") @RequestParam(defaultValue = "0") int start,
                        @Parameter(description = "Số bản ghi mỗi trang (tối đa 50)") @RequestParam(defaultValue = "10") int pageSize) {
                CheckinHistoryRequest conditon = CheckinHistoryRequest.builder()
                                .userId(userId)
                                .start(start)
                                .pageSize(pageSize)
                                .build();
                return ResponseEntity.ok(
                                CommonResponseVO.<PaginationResponseVO<CheckinHistoryResponse>>builder()
                                                .successOrNot(CommonConstants.YES_FLAG)
                                                .statusCode(StatusCodeConstants.SUCCESS)
                                                .data(checkinService.getCheckinHistory(conditon))
                                                .build());

        }
}
