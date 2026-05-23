package com.neekon.daily_checkin.common.exception;

import java.io.Serial;

import com.neekon.daily_checkin.common.constant.StatusCodeConstants;

import lombok.Getter;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;
    private final String message;
    private final String statusCode;

    public BusinessException(String message, String statuscode) {
        this.message = message;
        this.statusCode = statuscode;
    }

    public BusinessException(String message) {
        this(message, StatusCodeConstants.FAIL);
    }

    public BusinessException(String message, Throwable cause) {
        this(message, StatusCodeConstants.FAIL, cause);
    }

    public BusinessException(String message, String statusCode, Throwable cause) {
        super(cause);
        this.message = message;
        this.statusCode = statusCode;
    }
}