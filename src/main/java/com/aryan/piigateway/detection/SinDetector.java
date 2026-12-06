package com.aryan.piigateway.detection;

import java.util.regex.Pattern;

public class SinDetector extends RegexDetector {
    private static final Pattern SIN_PATTERN = Pattern.compile("(?<!\\d)\\d{3}[- ]?\\d{3}[- ]?\\d{3}(?!\\d)");
    public SinDetector() {super(SIN_PATTERN, PiiType.SIN);}

    @Override
    protected boolean isValid(String candidate) {
        return LuhnValidator.isValid(candidate.replaceAll("[- ]", ""));
    }
}
