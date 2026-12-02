package ca.campusbank.atm.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class AmountValidator {
    private static final Pattern AMOUNT_PATTERN =
            Pattern.compile("\\d+(?:\\.\\d{1,2})?");

    private AmountValidator() {}

    public static BigDecimal parse(String input)
            throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter an amount.");
        }

        String value = input.trim();
        if (!AMOUNT_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Enter a positive amount with at most two decimal places.");
        }

        BigDecimal amount = new BigDecimal(value);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.precision() > 12) {
            throw new IllegalArgumentException("Amount is too large.");
        }
        return amount.setScale(2);
    }
}
