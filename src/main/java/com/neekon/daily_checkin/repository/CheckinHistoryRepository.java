package com.neekon.daily_checkin.repository;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.neekon.daily_checkin.entity.CheckinHistory;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Mapper
public interface CheckinHistoryRepository {

        void insert(CheckinHistory history);

        /**
         * Kiểm tra user đã điểm danh vào ngày cụ thể chưa.
         * Dùng trong double-check sau khi acquire distributed lock.
         */
        boolean existsByUserIdAndCheckinDate(@Param("userId") Long userId,
                        @Param("checkinDate") LocalDate checkinDate);

        /**
         * Đếm số lần điểm danh của user trong một khoảng thời gian.
         * Dùng để tính dayInStreak (lần thứ mấy trong tháng).
         */
        long countByUserIdAndDateRange(@Param("userId") Long userId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Lấy toàn bộ lịch sử điểm danh trong tháng, sắp xếp theo ngày tăng dần.
         * Dùng để render trạng thái 7 ô điểm danh trên UI.
         */
        List<CheckinHistory> findByUserIdAndDateRangeOrderByDateAsc(@Param("userId") Long userId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        int countByUserId(@Param("userId") Long userId);

        List<CheckinHistory> findByUserIdOrderByDateDescPaginated(
                        @Param("userId") Long userId,
                        @Param("start") int start,
                        @Param("pageSize") int pageSize);
}
