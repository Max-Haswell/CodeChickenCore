package codechicken.lib.asm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

class ClassConstantPoolParserTest {

    private static byte[] sampleClass() {
        ClassWriter writer = new ClassWriter(0);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "example/Sample", null, "java/lang/Object", null);
        writer.visitEnd();
        return writer.toByteArray();
    }

    @Test
    void findsClassAndSuperclassNames() {
        byte[] bytes = sampleClass();
        assertTrue(new ClassConstantPoolParser("example/Sample").find(bytes));
        assertTrue(new ClassConstantPoolParser("java/lang/Object").find(bytes));
    }

    @Test
    void reportsMissingStringsAndEmptyInput() {
        byte[] bytes = sampleClass();
        assertFalse(new ClassConstantPoolParser("missing/Type").find(bytes));
        assertFalse(new ClassConstantPoolParser("example/Sample").find(null));
        assertFalse(new ClassConstantPoolParser("example/Sample").find(new byte[0]));
    }
}
