package codechicken.core.launch;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses the byte-size notation used by the RAM configuration. */
final class SizeParser {

    private static final Pattern SIZE_PATTERN = Pattern.compile(
            "^\\s*([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?)\\s*([KMG]?)B?\\s*$",
            Pattern.CASE_INSENSITIVE);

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

        final double value;
        try {
            value = Double.parseDouble(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid size: " + text, e);
        }

        if (value < 0) throw new IllegalArgumentException("Size must not be negative: " + text);

        char unit = matcher.group(2).isEmpty() ? 'B' : Character.toUpperCase(matcher.group(2).charAt(0));
        double multiplier;
        switch (unit) {
            case 'K':
                multiplier = 1024;
                break;
            case 'M':
                multiplier = 1024 * 1024;
                break;
            case 'G':
                multiplier = 1024 * 1024 * 1024;
                break;
            default:
                multiplier = 1;
                break;
        }

        double bytes = value * multiplier;
        if (Double.isNaN(bytes) || Double.isInfinite(bytes) || bytes > Long.MAX_VALUE || bytes < Long.MIN_VALUE) {
            throw new IllegalArgumentException("Size is out of range: " + text);
        }

        double gibibytes = value * 1024 * 1024 * 1024L;
        if (Double.isNaN(gibibytes) || Double.isInfinite(gibibytes)
                || gibibytes > Long.MAX_VALUE
                || gibibytes < Long.MIN_VALUE) {
            // The legacy intermediate calculation can saturate even when the final byte count
            // fits in a long. Use the direct calculation for that edge case.
            return Math.round(bytes);
        }

        // Keep the legacy calculation for normal inputs. In particular, converting through
        // GiB before dividing preserves the rounding behavior of existing configurations.
        long result = Math.round(gibibytes);
        switch (unit) {
            default:
                result /= 1024;
                // fall through
            case 'K':
                result /= 1024;
                // fall through
            case 'M':
                result /= 1024;
                // fall through
            case 'G':
                return result;
        }
    }
}
