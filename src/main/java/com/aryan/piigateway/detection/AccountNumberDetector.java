package com.aryan.piigateway.detection;

import java.util.regex.Pattern;

public class AccountNumberDetector extends RegexDetector {
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile(
            // B: keyword (+ optional "#", ":", "is", "no.", "number") right before 7–12 digits
            "(?<=\\b(?:account|acct|acc|a/c)\\s{0,3}(?:#|:|is|no\\.?|number)?\\s{0,3})(?<!\\d)\\d{7,12}(?!\\d)"
                    // C: branch-institution-account, e.g. 12345-001-1234567
                    + "|(?<!\\d)\\d{5}-\\d{3}-\\d{7,12}(?!\\d)",
            Pattern.CASE_INSENSITIVE);
    public AccountNumberDetector() {
        super(ACCOUNT_NUMBER_PATTERN, PiiType.ACCOUNT_NUMBER);
    }
}
