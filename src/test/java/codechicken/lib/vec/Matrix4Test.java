package codechicken.lib.vec;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Matrix4Test {

    private static void assertVector(Vector3 actual, double x, double y, double z) {
        assertEquals(x, actual.x, 1.0E-6);
        assertEquals(y, actual.y, 1.0E-6);
        assertEquals(z, actual.z, 1.0E-6);
    }

    @Test
    void translationAndScaleComposeInMatrixOrder() {
        Matrix4 matrix = new Matrix4().translate(1, 2, 3).scale(2);
        Vector3 vector = new Vector3(4, 5, 6);
        matrix.apply(vector);
        assertVector(vector, 9, 12, 15);
    }

    @Test
    void vectorScaleUsesIndependentAxes() {
        Vector3 vector = new Vector3(1, 1, 1);
        new Matrix4().scale(new Vector3(2, 3, 4)).apply(vector);
        assertVector(vector, 2, 3, 4);
    }

    @Test
    void rotationIsAppliedToVectors() {
        Vector3 vector = new Vector3(1, 0, 0);
        new Matrix4().rotate(Math.PI, new Vector3(0, 1, 0)).apply(vector);
        assertVector(vector, -1, 0, 0);
    }
}
