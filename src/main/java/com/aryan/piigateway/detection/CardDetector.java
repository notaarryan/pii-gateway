package com.aryan.piigateway.detection;

import java.util.regex.Pattern;

public class CardDetector extends RegexDetector {
    private static final Pattern CARD_PATTERN = Pattern.compile("(?<!\\d)\\d{4}[- ]?\\d{4}[- ]?\\d{4}[- ]?\\d{4}(?!\\d)|(?<!\\d)3[47]\\d{2}[- ]?\\d{6}[- ]?\\d{5}(?!\\d)");
    public CardDetector() {super(CARD_PATTERN, PiiType.CREDIT_CARD);}

    @Override
    protected boolean isValid(String candidate) {
        return LuhnValidator.isValid(candidate.replaceAll("[- ]", ""));
    }
}
