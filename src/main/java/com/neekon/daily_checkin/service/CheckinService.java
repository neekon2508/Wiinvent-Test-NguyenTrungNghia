package com.neekon.daily_checkin.service;

import com.neekon.daily_checkin.common.model.PaginationResponseVO;
import com.neekon.daily_checkin.dto.request.CheckinHistoryRequest;
import com.neekon.daily_checkin.dto.response.CheckinHistoryResponse;
import com.neekon.daily_checkin.dto.response.CheckinResponse;
import com.neekon.daily_checkin.dto.response.CheckinStatusResponse;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

public interface CheckinService {

    CheckinResponse checkin(Long userId);

    CheckinStatusResponse getCheckinStatus(Long userId);

    PaginationResponseVO<CheckinHistoryResponse> getCheckinHistory(CheckinHistoryRequest condition);
}
