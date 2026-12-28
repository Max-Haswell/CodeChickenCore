package codechicken.lib.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import codechicken.lib.vec.Vector3;

class CCRenderStateTest {

    @Test
    void copiesPrimitiveAttributeArraysWhenExpanding() {
        int[] copy = CCRenderState.copyOf(CCRenderState.colourAttrib(), new int[] { 1, 2, 3 }, 5);
        assertArrayEquals(new int[] { 1, 2, 3, 0, 0 }, copy);
    }

    @Test
    void copiesOnlyAvailableEntriesWhenShrinking() {
        int[] copy = CCRenderState.copyOf(CCRenderState.colourAttrib(), new int[] { 1, 2, 3 }, 2);
        assertArrayEquals(new int[] { 1, 2 }, copy);
    }

    @Test
    void copiesObjectAttributesWithoutSharingMutableEntries() {
        Vector3[] source = { new Vector3(1, 2, 3) };
        Vector3[] copy = CCRenderState.copyOf(CCRenderState.normalAttrib(), source, 2);

        assertEquals(2, copy.length);
        assertNotSame(source[0], copy[0]);
        assertEquals(source[0], copy[0]);
        assertNull(copy[1]);
    }
}
