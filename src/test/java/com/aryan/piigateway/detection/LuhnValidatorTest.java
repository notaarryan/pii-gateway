package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class LuhnValidatorTest {
    @ParameterizedTest(name = "{0}")
    @DisplayName("Valid numbers pass")
    @ValueSource(strings = {"4012888888881881", "5555555555554444", "378282246310005", "046454286"})
    void validNumbersPass(String input) {
        assertTrue(LuhnValidator.isValid(input));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Invalid numbers do not pass")
    @ValueSource(strings = {"5555555555154444", "372282246310005", "046454287", "4012888888881882"})
    void invalidNumbersDoNotPass(String input) {
        assertFalse(LuhnValidator.isValid(input));
    }

    @Test
    @DisplayName("Handles null input")
    void handlesNullInput() {
        assertThrows(NullPointerException.class, () -> LuhnValidator.isValid(null));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @DisplayName("Handles illegal arguments")
    @ValueSource(strings = {"", "4012-8888", "abc", "5"})
    void handlesIllegalArguments(String input) {
        assertThrows(IllegalArgumentException.class, () -> LuhnValidator.isValid(input));
    }
}
