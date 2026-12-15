package com.devconnect.DevConnect.dto.developer;

/**
 * Regular expressions shared by the developer request DTOs, so create, PUT and PATCH
 * apply the same format rules.
 */
final class DeveloperFieldRules {

    private DeveloperFieldRules() {}

    /** Optional leading +, then 7 to 15 digits. */
    static final String PHONE_REGEX = "^\\+?[0-9]{7,15}$";
    static final String PHONE_MESSAGE =
            "Phone number must be 7-15 digits, optionally starting with +";

    /** https://github.com/<username>[/...] */
    static final String GITHUB_URL_REGEX = "^https?://(www\\.)?github\\.com/[A-Za-z0-9-]{1,39}(/.*)?$";
    static final String GITHUB_URL_MESSAGE =
            "GitHub URL must look like https://github.com/<username>";

    /** Same as GITHUB_URL_REGEX but also accepts "" (PATCH uses "" to clear the field). */
    static final String GITHUB_URL_OR_EMPTY_REGEX = "^$|" + GITHUB_URL_REGEX;

    /** At least one non-whitespace character (used by PATCH, where null is allowed). */
    static final String NOT_BLANK_REGEX = "(?s).*\\S.*";
}
