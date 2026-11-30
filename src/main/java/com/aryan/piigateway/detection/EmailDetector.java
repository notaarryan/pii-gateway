package com.aryan.piigateway.detection;

import java.util.regex.Pattern;

public final class EmailDetector extends RegexDetector {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}");
    public EmailDetector() {
        super(EMAIL_PATTERN, PiiType.EMAIL);
    }
}
