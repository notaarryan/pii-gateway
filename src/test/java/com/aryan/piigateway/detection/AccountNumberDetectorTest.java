package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AccountNumberDetectorTest {
    PiiMatch match(int start, int end, String value) {
        return new PiiMatch(PiiType.ACCOUNT_NUMBER, start, end, value);
    }
    @ParameterizedTest(name = "{0}")
    @DisplayName("Finds account number")
    @CsvSource({ "'my account is 1234567', 14, 21, '1234567'",
            "'acct # 1234567',         7, 14, '1234567'",
            "'ACCT: 1234567',          6, 13, '1234567'",
            "'a/c 1234567',            4, 11, '1234567'",
            "'12345-001-1234567',      0, 17, '12345-001-1234567'",
            "'acc 1234567',            4, 11, '1234567'",
            "'acct 123456789012',      5, 17, '123456789012'"})
    void findsAccountNumber(String input, int start, int end, String value) {
        AccountNumberDetector and = new AccountNumberDetector();
        List<PiiMatch> result = and.find(input);
        assertEquals(List.of(match(start, end, value)), result);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ignores non account numbers")
    @ValueSource(strings = {"order 48213907", "1234567", "acct 123456", "acct 1234567890123"})
    void ignoresNonAccountNumbers(String input) {
        AccountNumberDetector and = new AccountNumberDetector();
        List<PiiMatch> result = and.find(input);
        assertEquals(List.of(), result);
    }
}
