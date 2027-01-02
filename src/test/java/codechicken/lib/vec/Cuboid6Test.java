package codechicken.lib.vec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Cuboid6Test {

    @Test
    void centerIsCalculatedFromBothCorners() {
        Vector3 center = new Cuboid6(0, 0, 0, 2, 4, 6).center();
        assertEquals(1, center.x);
        assertEquals(2, center.y);
        assertEquals(3, center.z);
    }

    @Test
    void intersectionRejectsTouchingAndDisjointBoxes() {
        Cuboid6 box = new Cuboid6(0, 0, 0, 1, 1, 1);
        assertTrue(box.intersects(new Cuboid6(0.5, 0.5, 0.5, 2, 2, 2)));
        assertFalse(box.intersects(new Cuboid6(1, 0, 0, 2, 1, 1)));
        assertFalse(Cuboid6.intersects(null, box));
    }
}
