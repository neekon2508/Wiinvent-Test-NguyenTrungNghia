package com.neekon.daily_checkin.dto.request;

import com.neekon.daily_checkin.common.model.PaginationRequestVO;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class CheckinHistoryRequest extends PaginationRequestVO {
    Long userId;
}
