package com.aryan.piigateway.evaluation;

import com.aryan.piigateway.detection.PiiMatch;
import com.aryan.piigateway.detection.PiiType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LabelledSampleTest {
    @Test
    @DisplayName("Null text is rejected and throws Null Pointer Exception")
    void nullTextIsRejected() {
        Exception ex = assertThrows(NullPointerException.class, () -> new LabelledSample(null, List.of()));
        assertEquals("text must not be null", ex.getMessage());
    }

    @Test
    @DisplayName("Null expected PiiMatch list is rejected and throws Null Pointer Exception")
    void nullExpectedIsRejected() {
        Exception ex = assertThrows(NullPointerException.class, () -> new LabelledSample("hello", null));
        assertEquals("expected list of matches must not be null", ex.getMessage());
    }

    @Test
    @DisplayName("Expected list cannot be modified")
    void expectedListCannotBeModified() {
        LabelledSample sample = new LabelledSample("Hello 123@g.com", new ArrayList<>());
        assertThrows(UnsupportedOperationException.class, () -> sample.expected().add(new PiiMatch(PiiType.EMAIL, 6, 15, "123@g.com")));
    }

    @Test
    @DisplayName("Modifying original list does not change sample")
    void modifyingOriginalListDoesNotChangeSample() {
        List<PiiMatch> list = new ArrayList<>(List.of(new PiiMatch(PiiType.EMAIL, 6, 15, "123@g.com")));
        LabelledSample sample = new LabelledSample("Hello 123@g.com", list);
        list.add(new PiiMatch(PiiType.EMAIL, 6, 15, "123@g.com"));
        assertEquals(1, sample.expected().size());
    }
}
