package sportsclub.util;

import java.time.YearMonth;
import java.util.regex.Pattern;

/**
 * Central input validation used by constructors and setters.
 * Invalid input throws {@link IllegalArgumentException} (an unchecked exception),
 * because it is a programming / data-entry error rather than a business rule.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{8,15}$");

    private Validator() {
        // utility class - no instances
    }

    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty.");
        }
        return value.trim();
    }

    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null.");
        }
        return value;
    }

    public static int requirePositive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive (was " + value + ").");
        }
        return value;
    }

    public static int requireNonNegative(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative (was " + value + ").");
        }
        return value;
    }

    public static double requireNonNegative(double value, String field) {
        if (value < 0 || Double.isNaN(value)) {
            throw new IllegalArgumentException(field + " must not be negative (was " + value + ").");
        }
        return value;
    }

    public static int requireRange(int value, int min, int max, String field) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    field + " must be between " + min + " and " + max + " (was " + value + ").");
        }
        return value;
    }

    public static String requireEmail(String email) {
        String e = requireText(email, "Email");
        if (!EMAIL.matcher(e).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        return e;
    }

    /**
     * Checks a payment card number (13-19 digits, Luhn checksum).
     *
     * @return the digits without spaces
     */
    public static String requireCardNumber(String number) {
        String digits = requireText(number, "Card number").replace(" ", "").replace("-", "");
        if (!digits.matches("\\d{13,19}")) {
            throw new IllegalArgumentException("Card number must have 13 to 19 digits.");
        }
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        if (sum % 10 != 0) {
            throw new IllegalArgumentException("Card number is not valid - please check the digits.");
        }
        return digits;
    }

    /** Checks a card expiry date in the form MM/YY that is not in the past. */
    public static YearMonth requireExpiry(String mmYy) {
        String text = requireText(mmYy, "Expiry date");
        if (!text.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new IllegalArgumentException("Expiry date must look like MM/YY, e.g. 08/28.");
        }
        YearMonth expiry = YearMonth.of(2000 + Integer.parseInt(text.substring(3)),
                Integer.parseInt(text.substring(0, 2)));
        if (expiry.isBefore(YearMonth.now())) {
            throw new IllegalArgumentException("This card has expired.");
        }
        return expiry;
    }

    public static String requireCvv(String cvv) {
        String c = requireText(cvv, "CVV");
        if (!c.matches("\\d{3,4}")) {
            throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
        }
        return c;
    }

    public static String requirePhone(String phone) {
        String p = requireText(phone, "Phone").replace(" ", "").replace("-", "");
        if (!PHONE.matcher(p).matches()) {
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        }
        return p;
    }
}
