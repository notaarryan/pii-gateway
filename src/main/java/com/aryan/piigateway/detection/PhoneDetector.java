package com.aryan.piigateway.detection;

import java.util.regex.Pattern;

public final class PhoneDetector extends RegexDetector {
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?<!\\d)(?:\\+?1[-. ]?)?(?:\\([2-9][0-9]{2}\\)|[2-9][0-9]{2})[-. ]?[2-9][0-9]{2}[-. ]?[0-9]{4}(?!\\d)");
    public PhoneDetector() {
        super(PHONE_PATTERN, PiiType.PHONE);
    }
}
