package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EmailDetectorTest {

    static PiiMatch match(int start, int end, String value) {
        return new PiiMatch(PiiType.EMAIL, start, end, value);
    }

    @Test
    @DisplayName("EmailDetector detects one email")
    void detectsOneEmail() {
        EmailDetector ed = new EmailDetector();
        List<PiiMatch> result = ed.find("Hello my email is xyz@gmail.com");
        assertEquals(List.of(match(18, 31, "xyz@gmail.com")), result);
    }

    @Test
    @DisplayName("Email detector detects two emails")
    void detectsTwoEmails() {
        EmailDetector ed = new EmailDetector();
        List<PiiMatch> result = ed.find("Hello my emails are xyz@gmail.com pqr@gmail.com");
        assertEquals(List.of(match(20, 33, "xyz@gmail.com"), match(34, 47, "pqr@gmail.com")), result);
    }

    @Test
    @DisplayName("Correctly identifies start and end")
    void correctStartAndEnd() {
        EmailDetector ed = new EmailDetector();
        String text = "xyz@gmail.com";
        List<PiiMatch> result = ed.find(text);
        assertEquals(List.of(match(0, text.length(), text)), result);
    }

    @Test
    @DisplayName("Returns empty PiiMatch list on empty string input")
    void emptyListOnEmptyString() {
        EmailDetector ed = new EmailDetector();
        assertEquals(List.of(), ed.find(""));
    }

    @Test
    @DisplayName("Throws NullPointerException on null input")
    void handlesNullInput() {
        EmailDetector ed = new EmailDetector();
        assertThrows(NullPointerException.class, () -> ed.find(null));
    }

    @ParameterizedTest(name = "Value = {0}")
    @CsvSource({"@b.x", "a@b", "abc@123"})
    @DisplayName("Returns empty list for near-email strings that aren't valid emails")
    void correctlyIdentifiesIncorrectEmails(String value) {
        EmailDetector ed = new EmailDetector();
        assertEquals(List.of(), ed.find(value));
    }

    @Test
    @DisplayName("Matches a long TLD in full, so no partial mask leaks part of the email")
    void fullEmailMatch() {
        EmailDetector ed = new EmailDetector();
        List<PiiMatch> result = ed.find("a@b.photography");
        assertEquals(List.of(match(0, "a@b.photography".length(), "a@b.photography")), result);
    }
}
