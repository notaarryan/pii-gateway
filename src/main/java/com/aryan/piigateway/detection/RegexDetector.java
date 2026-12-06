package com.aryan.piigateway.detection;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class RegexDetector implements Detector {
    private final Pattern pattern;
    private final PiiType type;

    protected RegexDetector(Pattern pattern, PiiType type) {
        this.pattern = Objects.requireNonNull(pattern, "pattern must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
    }

    @Override
    public final List<PiiMatch> find(String text) {
        Objects.requireNonNull(text, "text must not be null");
        Matcher matcher = pattern.matcher(text);
        List<PiiMatch> matches = new ArrayList<>();
        while (matcher.find()) {
            if (isValid(matcher.group())) {
                matches.add(new PiiMatch(type, matcher.start(), matcher.end(), matcher.group()));
            }
        }
        return List.copyOf(matches);
    }

    protected boolean isValid(String candidate) {
        return true;
    }
}
