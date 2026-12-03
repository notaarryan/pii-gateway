package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PhoneDetectorTest {
    PiiMatch match(int start, int end, String value) {
        return new PiiMatch(PiiType.PHONE, start, end, value);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Correctly matches phone in each supported format")
    @ValueSource(strings = {"519-555-1234", "(519) 555-1234", "519 555 1234", "519.555.1234", "5195551234", "+1 519-555-1234", "1-519-555-1234", "+15195551234", "15195551234", "1.519.555.1234"})
    void findsPhoneInEachSupportedFormat(String input) {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find(input);
        assertEquals(List.of(match(0, input.length(), input)), result);
    }

    @Test
    @DisplayName("Correctly matches two phones and in correct order")
    void findsTwoPhonesInOrder() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("My phone is 519-555-1234 and (519) 555-1234");
        assertEquals(List.of(match(12, 24, "519-555-1234"), match(29, 43, "(519) 555-1234")), result);
    }

    @Test
    @DisplayName("Finds phone at start and end of text")
    void findsPhoneAtStartAndEndOfText() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("519 555 1234 and +1 519-555-1234");
        assertEquals(List.of(match(0, 12, "519 555 1234"), match(17, 32, "+1 519-555-1234")), result);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ignores area code starting with zero or one")
    @ValueSource(strings = {"019-555-1234", "(119) 555-1234"})
    void ignoresAreaCodeStartingWithZeroOrOne(String input) {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find(input);
        assertEquals(List.of(), result);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ignores exchange starting with zero or one")
    @ValueSource(strings = {"519-055-1234", "(519) 155-1234"})
    void ignoresExchangeStartingWithZeroOrOne(String input) {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find(input);
        assertEquals(List.of(), result);
    }

    @Test
    @DisplayName("Ignores seven digit number")
    void ignoresSevenDigitNumber() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("555-1234");
        assertEquals(List.of(), result);
    }

    @Test
    @DisplayName("Ignore digits inside longer number")
    void ignoresDigitsInsideLongerNumber() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("4012888888881881");
        assertEquals(List.of(), result);
    }

    @Test
    @DisplayName("Returns empty list when no phone number is passed")
    void returnsEmptyListWhenNoPhone() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("My name is XYZABC");
        assertEquals(List.of(), result);
    }

    @Test
    @DisplayName("Stops match before extension")
    void stopsMatchBeforeExtension() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("519-555-1234 x22");
        assertEquals(List.of(match(0, 12, "519-555-1234")), result);
    }

    @Test
    @DisplayName("Throws NullPointerException on null input text")
    void throwsNullPointerExceptionOnNullText() {
        PhoneDetector pd = new PhoneDetector();
        assertThrows(NullPointerException.class, () -> pd.find(null));
    }

    @Test
    @DisplayName("Excludes unclosed bracket from match")
    void excludesUnclosedBracketFromMatch() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("(519-555-1234");
        assertEquals(List.of(match(1, 13, "519-555-1234")), result);
    }

    @Test
    @DisplayName("Ignores card number with spaces")
    void ignoresCardNumberWithSpaces() {
        PhoneDetector pd = new PhoneDetector();
        List<PiiMatch> result = pd.find("4012 8888 8888 1881");
        assertEquals(List.of(), result);
    }
}
