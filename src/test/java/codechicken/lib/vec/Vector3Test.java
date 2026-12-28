package codechicken.lib.vec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Vector3Test {

    private static void assertVector(Vector3 actual, double x, double y, double z) {
        assertEquals(x, actual.x, 1.0E-6);
        assertEquals(y, actual.y, 1.0E-6);
        assertEquals(z, actual.z, 1.0E-6);
    }

    @Test
    void arithmeticMutatesAndReturnsTheSameVector() {
        Vector3 vector = new Vector3(1, 2, 3);
        assertSame(vector, vector.add(new Vector3(4, 5, 6)));
        assertVector(vector, 5, 7, 9);
        assertSame(vector, vector.multiply(2));
        assertVector(vector, 10, 14, 18);
        assertSame(vector, vector.subtract(new Vector3(1, 2, 3)));
        assertVector(vector, 9, 12, 15);
    }

    @Test
    void crossProductUsesRightHandedCoordinates() {
        Vector3 vector = new Vector3(1, 0, 0).crossProduct(new Vector3(0, 1, 0));
        assertVector(vector, 0, 0, 1);
        assertEquals(32, new Vector3(1, 2, 3).dotProduct(new Vector3(4, 5, 6)));
    }

    @Test
    void normalizationHandlesZeroAndNonZeroVectors() {
        assertVector(new Vector3(3, 4, 0).normalize(), 0.6, 0.8, 0);
        assertVector(new Vector3().normalize(), 0, 0, 0);
    }

    @Test
    void rotationAroundYAxisPreservesLength() {
        Vector3 vector = new Vector3(1, 0, 0);
        vector.rotate(Math.PI / 2, new Vector3(0, 1, 0));
        assertVector(vector, 0, 0, -1);
        assertTrue(Math.abs(vector.mag() - 1) < 1.0E-5);
    }
}
