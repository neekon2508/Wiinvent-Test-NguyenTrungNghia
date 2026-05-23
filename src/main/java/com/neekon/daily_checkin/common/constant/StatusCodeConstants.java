package com.neekon.daily_checkin.common.constant;

import lombok.experimental.UtilityClass;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

@UtilityClass
public class StatusCodeConstants {

    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";

    public static final String APPROVAL_EXCEPTION = "APPROVAL_EXCEPTION";
    public static final String MANDATORY_PARAM_ERROR = "MANDATORY_PARAM_ERROR";
    public static final String PARAMETER_VALUE_ERROR = "PARAMETER_VALUE_ERROR";
    public static final String DUPLICATED_VALUE_ERROR = "DUPLICATED_VALUE_ERROR";
    public static final String EXPECTATION_FAILED = "EXPECTATION_FAILED";
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

    // User
    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String USERNAME_ALREADY_EXISTS = "USERNAME_ALREADY_EXISTS";
    public static final String INSUFFICIENT_POINTS = "INSUFFICIENT_POINTS";

    // Check-in
    public static final String OUTSIDE_CHECKIN_WINDOW = "OUTSIDE_CHECKIN_WINDOW";

    public static final String ALREADY_CHECKED_IN_TODAY = "ALREADY_CHECKED_IN_TODAY";

    public static final String MONTHLY_CHECKIN_LIMIT_REACHED = "MONTHLY_CHECKIN_LIMIT_REACHED";

    public static final String CHECKIN_LOCK_FAILED = "CHECKIN_LOCK_FAILED";
}
