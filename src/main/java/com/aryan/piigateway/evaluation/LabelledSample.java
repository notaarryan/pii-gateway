package com.aryan.piigateway.evaluation;

import com.aryan.piigateway.detection.PiiMatch;

import java.util.List;
import java.util.Objects;

public record LabelledSample(String text, List<PiiMatch> expected) {
    public LabelledSample {
        Objects.requireNonNull(text, "text must not be null");
        Objects.requireNonNull(expected, "expected list of matches must not be null");
        expected = List.copyOf(expected);
    }

    public String text() {
        return text;
    }

    public List<PiiMatch> expected() {
        return expected;
    }
}
