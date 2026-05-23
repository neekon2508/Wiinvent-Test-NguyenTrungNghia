package com.neekon.daily_checkin.repository;

import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.neekon.daily_checkin.entity.User;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Mapper
public interface UserRepository {

        void insert(User user);

        User findById(@Param("id") Long id);

        User findByIdForUpdate(@Param("id") Long id);

        boolean existsById(@Param("id") Long id);

        boolean existsByUsername(@Param("username") String username);

        int addPoints(@Param("userId") Long userId,
                        @Param("points") int points,
                        @Param("now") LocalDateTime now);

        int deductPoints(@Param("userId") Long userId,
                        @Param("points") long points,
                        @Param("now") LocalDateTime now);
}
