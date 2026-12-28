package codechicken.core.launch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SizeParserTest {

    @Test
    void parsesSupportedUnits() {
        assertEquals(512, SizeParser.parse("512B"));
        assertEquals(2048, SizeParser.parse("2K"));
        assertEquals(3 * 1024 * 1024, SizeParser.parse("3MB"));
        assertEquals(4L * 1024 * 1024 * 1024, SizeParser.parse("4GB"));
        assertEquals(1024, SizeParser.parse("1024"));
        assertEquals(1000000000000L, SizeParser.parse("1000000000000"));
    }

    @Test
    void acceptsWhitespaceCaseDecimalsAndExponents() {
        assertEquals(1536, SizeParser.parse(" 1.5k "));
        assertEquals(2L * 1024 * 1024 * 1024, SizeParser.parse("2gb"));
        assertEquals(1000, SizeParser.parse("1e3"));
    }

    @Test
    void handlesLongBoundariesWithoutSilentOverflow() {
        assertEquals(Long.MAX_VALUE, SizeParser.parse(Long.toString(Long.MAX_VALUE)));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("9223372036854775808"));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("8589934592G"));
    }

    @Test
    void rejectsEmptyAndMalformedInputClearly() {
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse(" \t"));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("3TB"));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("3GBjunk"));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("-1GB"));
        assertThrows(IllegalArgumentException.class, () -> SizeParser.parse("1e999"));
    }
}
