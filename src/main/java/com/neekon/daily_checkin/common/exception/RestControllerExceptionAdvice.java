package com.neekon.daily_checkin.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.neekon.daily_checkin.common.constant.CommonConstants;
import com.neekon.daily_checkin.common.model.CommonResponseVO;

import lombok.extern.slf4j.Slf4j;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@Slf4j
@RestControllerAdvice
public class RestControllerExceptionAdvice {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<CommonResponseVO<?>> customBusinessExceptionHandler(BusinessException e) {
        log.error("[customBusinessExceptionHandler]" + e.getMessage(), e);

        return new ResponseEntity<>(CommonResponseVO.builder()
                .successOrNot(CommonConstants.NO_FLAG)
                .statusCode(e.getStatusCode())
                .data(e.getMessage())
                .build(), HttpStatus.OK);
    }
}
