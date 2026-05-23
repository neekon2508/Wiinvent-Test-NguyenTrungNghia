package com.neekon.daily_checkin.common.constant;

/***
 * @author Nguyen Trung Nghia
 * @since 2026.05.23
 */

public class MessageConstants {

    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";

    public static final String APPROVAL_EXCEPTION = "APPROVAL_EXCEPTION";
    public static final String MANDATORY_PARAM_ERROR = "MANDATORY_PARAM_ERROR";
    public static final String PARAMETER_VALUE_ERROR = "PARAMETER_VALUE_ERROR";
    public static final String DUPLICATED_VALUE_ERROR = "DUPLICATED_VALUE_ERROR";
    public static final String EXPECTATION_FAILED = "EXPECTATION_FAILED";
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

    // User
    public static final String USER_NOT_FOUND = "User not found!";
    public static final String USERNAME_ALREADY_EXISTS = "Username already exists!";
    public static final String INSUFFICIENT_POINTS = "Insufficient Lotus+ points to perform the operation.";

    // Check-in
    public static final String OUTSIDE_CHECKIN_WINDOW = "Outside of scheduled attendance times. Valid hours: 9:00 AM–11:00 AM and 7:00 PM–9:00 PM";

    public static final String ALREADY_CHECKED_IN_TODAY = "You've already checked in today. Please come back tomorrow!";

    public static final String MONTHLY_CHECKIN_LIMIT_REACHED = "You have checked in 7 times this month. The count will reset at the beginning of next month!";

    public static final String CHECKIN_LOCK_FAILED = "The system is processing your request, please try again later.";
}
