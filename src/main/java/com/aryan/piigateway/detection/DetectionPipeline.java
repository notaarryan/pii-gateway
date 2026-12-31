package com.aryan.piigateway.detection;

import java.util.ArrayList;
import java.util.List;

public class DetectionPipeline implements Detector {
    private final List<Detector> detectors;

    public DetectionPipeline(List<Detector> detectors) {
        this.detectors = detectors;
    }

    @Override
    public List<PiiMatch> find(String text) {
        List<PiiMatch> allMatches = new ArrayList<>();
        for (Detector detector : detectors) {
            allMatches.addAll(detector.find(text));
        }
        List<PiiMatch> sorted = PiiMatches.sortedByStart(allMatches);

        if (sorted.isEmpty()) {
            return sorted;
        }
        List<PiiMatch> resolved = new ArrayList<>();
        PiiMatch current = sorted.get(0);
        for (int i = 1; i < sorted.size(); i++) {
            PiiMatch next = sorted.get(i);
            if (current.overlaps(next)) {
                if (next.end() <= current.end()) {
                    // next is inside current: keep current, unless the spans are identical
                    // and next is more sensitive
                    boolean sameSpan = next.start() == current.start() && next.end() == current.end();
                    if (sameSpan && next.type().isMoreSensitiveThan(current.type())) {
                        current = next;
                    }
                } else {
                    // partial overlap: merge into one span with the more sensitive type
                    PiiType type = next.type().isMoreSensitiveThan(current.type()) ? next.type() : current.type();
                    current = new PiiMatch(type, current.start(), next.end(), text.substring(current.start(), next.end()));
                }
            } else {
                resolved.add(current);
                current = next;
            }
        }
        resolved.add(current);
        return resolved;
    }
}