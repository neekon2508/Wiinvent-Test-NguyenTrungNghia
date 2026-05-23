package com.neekon.daily_checkin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Getter
@NoArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "Username không được để trống")
    @Size(min = 3, max = 100, message = "Username phải từ 3 đến 100 ký tự")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username chỉ được chứa chữ cái, số và dấu gạch dưới")
    private String username;

    @NotBlank(message = "Tên hiển thị không được để trống")
    @Size(min = 1, max = 200, message = "Tên hiển thị phải từ 1 đến 200 ký tự")
    private String displayName;

    @Size(max = 500, message = "URL avatar không được vượt quá 500 ký tự")
    private String avatarUrl;
}
