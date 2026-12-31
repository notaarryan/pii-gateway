package com.aryan.piigateway.detection;

public enum PiiType {
    EMAIL("EMAIL"),
    PHONE("PHONE"),
    CREDIT_CARD("CARD"),
    SIN("SIN"),
    ACCOUNT_NUMBER("ACCOUNT"),
    PERSON("PERSON");
    private final String tokenLabel;

    PiiType(String tokenLabel) {
        this.tokenLabel = tokenLabel;
    }

    public String tokenLabel() {
        return this.tokenLabel;
    }

    private int sensitivity() {
        return switch (this) {
            case CREDIT_CARD -> 6;
            case SIN -> 5;
            case ACCOUNT_NUMBER -> 4;
            case PHONE -> 3;
            case EMAIL -> 2;
            case PERSON -> 1;
        };
    }

    public boolean isMoreSensitiveThan(PiiType other) {
        return this.sensitivity() > other.sensitivity();
    }
}
