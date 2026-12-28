package codechicken.lib.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import codechicken.lib.vec.Vector3;

class Vertex5Test {

    @Test
    void copyOwnsPositionAndTextureCoordinates() {
        Vertex5 original = new Vertex5(1, 2, 3, 0.25, 0.75, 2);
        Vertex5 copy = original.copy();
        copy.set(4, 5, 6, 0.5, 0.5, 3);

        assertEquals(new Vector3(1, 2, 3), original.vec);
        assertEquals(0.25, original.uv.u);
        assertEquals(0.75, original.uv.v);
        assertEquals(2, original.uv.tex);
    }
}
