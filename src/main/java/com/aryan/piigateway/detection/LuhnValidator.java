package com.aryan.piigateway.detection;

import java.util.Objects;

public final class LuhnValidator {
    private LuhnValidator() {}

    public static boolean isValid(String input) {
        Objects.requireNonNull(input, "input cannot be null");
        if (!input.matches("\\d+")) {
            throw new IllegalArgumentException("input must contain only digits");
        }
        if (input.length() <= 2) {
            throw new IllegalArgumentException("input must contain more than two digits");
        }
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = input.length() - 1; i >= 0; i--) {
            int digit = input.charAt(i) - '0';
            if (doubleDigit) {
                digit*= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return (sum % 10 == 0);
    }
}
