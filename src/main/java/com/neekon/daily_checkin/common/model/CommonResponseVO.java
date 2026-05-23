package com.neekon.daily_checkin.common.model;

import com.neekon.daily_checkin.common.constant.CommonConstants;
import com.neekon.daily_checkin.common.constant.StatusCodeConstants;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CommonResponseVO<T> {

    @Schema(example = CommonConstants.YES_FLAG)
    private String successOrNot;

    @Schema(example = StatusCodeConstants.SUCCESS)
    private String statusCode;

    private T data;

}
