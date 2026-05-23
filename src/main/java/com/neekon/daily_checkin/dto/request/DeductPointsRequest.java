package com.neekon.daily_checkin.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Getter
@NoArgsConstructor
public class DeductPointsRequest {

    @NotNull(message = "Số điểm cần trừ không được để trống")
    @Min(value = 1, message = "Số điểm trừ phải ít nhất là 1")
    private Long points;

    @Size(max = 255, message = "Lý do không được vượt quá 255 ký tự")
    private String reason;
}