package codechicken.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReflectionManagerTest {

    @Test
    void acceptsReflectionWideningConversions() {
        assertTrue(ReflectionManager.isInstance(Short.TYPE, (byte) 1));
        assertTrue(ReflectionManager.isInstance(Integer.TYPE, (byte) 1));
        assertTrue(ReflectionManager.isInstance(Integer.TYPE, (short) 1));
        assertTrue(ReflectionManager.isInstance(Integer.TYPE, 'a'));
        assertTrue(ReflectionManager.isInstance(Long.TYPE, 1));
        assertTrue(ReflectionManager.isInstance(Float.TYPE, 1L));
        assertTrue(ReflectionManager.isInstance(Double.TYPE, 1.0f));
    }

    @Test
    void rejectsNarrowingAndUnrelatedConversions() {
        assertFalse(ReflectionManager.isInstance(Byte.TYPE, 1));
        assertFalse(ReflectionManager.isInstance(Short.TYPE, 1));
        assertFalse(ReflectionManager.isInstance(Character.TYPE, 1));
        assertFalse(ReflectionManager.isInstance(Float.TYPE, 1.0));
        assertFalse(ReflectionManager.isInstance(Long.TYPE, 1.0f));
        assertFalse(ReflectionManager.isInstance(Boolean.TYPE, 1));
        assertFalse(ReflectionManager.isInstance(Integer.TYPE, null));
    }

    @Test
    void keepsReferenceTypeChecks() {
        assertTrue(ReflectionManager.isInstance(String.class, "value"));
        assertFalse(ReflectionManager.isInstance(String.class, 1));
        assertFalse(ReflectionManager.isInstance(String.class, null));
    }
}
