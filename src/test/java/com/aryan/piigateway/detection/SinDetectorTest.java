package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SinDetectorTest {
    PiiMatch match(int end, String value) {
        return new PiiMatch(PiiType.SIN, 0, end, value);
    }
    @ParameterizedTest(name = "{0}")
    @DisplayName("Finds valid sin")
    @ValueSource(strings = {"046454286", "046 454 286","046-454-286"})
    void findsValidSins(String input) {
        SinDetector sd = new SinDetector();
        List<PiiMatch> result = sd.find(input);
        assertEquals(List.of(match(input.length(), input)), result);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ignores invalid sin")
    @ValueSource(strings = {"046 454 287", "0464542860"})
    void ignoresInvalidSins(String input) {
        SinDetector sd = new SinDetector();
        List<PiiMatch> result = sd.find(input);
        assertEquals(List.of(), result);
    }
}
