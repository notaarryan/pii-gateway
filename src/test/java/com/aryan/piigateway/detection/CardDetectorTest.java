package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class CardDetectorTest {
    PiiMatch match(int end, String value) {
        return new PiiMatch(PiiType.CREDIT_CARD, 0, end, value);
    }
    @ParameterizedTest(name = "{0}")
    @DisplayName("Finds valid cards")
    @ValueSource(strings = {"4012888888881881", "4012 8888 8888 1881", "4012-8888-8888-1881", "3782 822463 10005", "3782-822463-10005", "378282246310005"})
    void findsValidCards(String input) {
        CardDetector cd = new CardDetector();
        List<PiiMatch> result = cd.find(input);
        assertEquals(List.of(match(input.length(), input)), result);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ignores invalid cards")
    @ValueSource(strings = {"4012 8888 8888 1882", "40128888888818810"})
    void ignoresInvalidCards(String input) {
        CardDetector cd = new CardDetector();
        List<PiiMatch> result = cd.find(input);
        assertEquals(List.of(), result);
    }
}
