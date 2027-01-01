package com.aryan.piigateway.evaluation;

import com.aryan.piigateway.detection.PiiMatch;
import com.aryan.piigateway.detection.PiiType;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LabelledSampleParser {
    private static final Pattern TAGGED_PIECE = Pattern.compile("(?s)<([A-Z0-9_]+)>(.*?)</\\1>");
    private LabelledSampleParser() {}
    public static LabelledSample parse(String line) {
        StringBuilder cleanText = new StringBuilder();
        List<PiiMatch> matches = new ArrayList<>();
        Matcher matcher = TAGGED_PIECE.matcher(line);
        int lastEnd = 0;
        while (matcher.find()) {
            cleanText.append(line, lastEnd, matcher.start());
            int start = cleanText.length();
            cleanText.append(matcher.group(2));
            matches.add(new PiiMatch(PiiType.valueOf(matcher.group(1)), start, start+matcher.group(2).length(), matcher.group(2)));
            lastEnd = matcher.end();
        }
        cleanText.append(line, lastEnd, line.length());
        return new LabelledSample(cleanText.toString(), matches);
    }
}
