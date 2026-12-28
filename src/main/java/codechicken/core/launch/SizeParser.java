package codechicken.core.launch;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses the byte-size notation used by the RAM configuration. */
final class SizeParser {

    private static final Pattern SIZE_PATTERN = Pattern.compile(
            "^\\s*([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?)\\s*([KMG]?)B?\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final BigDecimal GIBIBYTE = BigDecimal.valueOf(1024L * 1024L * 1024L);
    private static final BigDecimal MAX_LONG_DECIMAL = BigDecimal.valueOf(Long.MAX_VALUE);
    private static final BigInteger MAX_LONG = BigInteger.valueOf(Long.MAX_VALUE);
    private static final BigInteger KIB = BigInteger.valueOf(1024L);

    private SizeParser() {}

    /**
     * Parses values such as {@code 512B}, {@code 2K}, {@code 3MB}, and {@code 4GB}. A missing unit means bytes.
     * Binary-unit conversion retains the legacy rounding behavior.
     *
     * @throws IllegalArgumentException if the input is null, empty, negative, malformed, or out of range
     */
    static long parse(String text) {
        if (text == null) throw new IllegalArgumentException("Size must not be null");
        if (text.trim().isEmpty()) throw new IllegalArgumentException("Size must not be empty");

        Matcher matcher = SIZE_PATTERN.matcher(text);
        if (!matcher.matches()) throw new IllegalArgumentException("Invalid size: " + text);

        final BigDecimal value;
        try {
            value = new BigDecimal(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid size: " + text, e);
        }

        if (value.signum() < 0) throw new IllegalArgumentException("Size must not be negative: " + text);

        char unit = matcher.group(2).isEmpty() ? 'B' : Character.toUpperCase(matcher.group(2).charAt(0));
        final BigDecimal multiplier;
        final int divisions;
        switch (unit) {
            case 'K':
                multiplier = BigDecimal.valueOf(1024L);
                divisions = 2;
                break;
            case 'M':
                multiplier = BigDecimal.valueOf(1024L * 1024L);
                divisions = 1;
                break;
            case 'G':
                multiplier = GIBIBYTE;
                divisions = 0;
                break;
            default:
                multiplier = BigDecimal.ONE;
                divisions = 3;
                break;
        }

        if (value.multiply(multiplier).compareTo(MAX_LONG_DECIMAL) > 0) {
            throw new IllegalArgumentException("Size is out of range: " + text);
        }

        // Keep the legacy calculation for normal inputs. In particular, converting through
        // GiB before dividing preserves the rounding behavior of existing configurations.
        // BigDecimal/BigInteger prevent the intermediate calculation from overflowing when
        // the final byte count is still representable by a long.
        BigInteger scaled = value.multiply(GIBIBYTE).setScale(0, RoundingMode.HALF_UP).toBigInteger();
        BigInteger result = scaled.divide(KIB.pow(divisions));
        if (result.compareTo(MAX_LONG) > 0) throw new IllegalArgumentException("Size is out of range: " + text);
        return result.longValue();
    }
}
