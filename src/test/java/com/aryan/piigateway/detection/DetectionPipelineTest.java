package com.aryan.piigateway.detection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DetectionPipelineTest {
    @Test
    @DisplayName("Returns empty list when no detectors")
    void returnsEmptyListWhenNoDetectors() {
        DetectionPipeline pipeline = new DetectionPipeline(List.of());
        List<PiiMatch> result = pipeline.find("email me at a@b.com");
        assertEquals(List.of(), result);
    }

    @Test
    @DisplayName("Returns single match unchanged")
    void returnsSingleMatchUnchanged() {
        PiiMatch email = new PiiMatch(PiiType.EMAIL, 12, 19, "a@b.com");
        Detector fakeEmail = text -> List.of(email);
        DetectionPipeline pipeline = new DetectionPipeline(List.of(fakeEmail));
        List<PiiMatch> result = pipeline.find("email me at a@b.com");
        assertEquals(List.of(email), result);
    }

    @Test
    @DisplayName("Sorts matches by start")
    void sortsMatchesByStart() {
        PiiMatch email = new PiiMatch(PiiType.EMAIL, 0, 5, "a@b.c");
        PiiMatch phone = new PiiMatch(PiiType.PHONE, 10, 20, "5195551234");
        Detector fakeEmail = text -> List.of(email);
        Detector fakePhone = text -> List.of(phone);
        DetectionPipeline pipeline = new DetectionPipeline(List.of(fakePhone, fakeEmail));
        List<PiiMatch> result = pipeline.find("a@b.c cal 5195551234");
        assertEquals(List.of(email, phone), result);
    }

    @Test
    @DisplayName("Keeps longer match when one contains the other")
    void keepsLongerMatchWhenOneContainsTheOther() {
        PiiMatch card = new PiiMatch(PiiType.CREDIT_CARD, 0, 19, "4111 1111 1111 1111");
        PiiMatch phone = new PiiMatch(PiiType.PHONE, 5, 17, "1111 1111 11");
        Detector fakeCard = text -> List.of(card);
        Detector fakePhone = text -> List.of(phone);
        DetectionPipeline pipeline = new DetectionPipeline(List.of(fakeCard, fakePhone));
        List<PiiMatch> result = pipeline.find("4111 1111 1111 1111");
        assertEquals(List.of(card), result);
    }

    @Test
    @DisplayName("Merges partial overlap with more sensitive type")
    void mergesPartialOverlapWithMoreSensitiveType() {
        PiiMatch card = new PiiMatch(PiiType.CREDIT_CARD, 0, 10, "4111111111");
        PiiMatch phone = new PiiMatch(PiiType.PHONE, 5, 15, "1111122222");
        Detector fakeCard = text -> List.of(card);
        Detector fakePhone = text -> List.of(phone);
        DetectionPipeline pipeline = new DetectionPipeline(List.of(fakeCard, fakePhone));
        List<PiiMatch> result = pipeline.find("411111111122222");
        assertEquals(List.of(new PiiMatch(PiiType.CREDIT_CARD, 0, 15, "411111111122222")), result);
    }
}
