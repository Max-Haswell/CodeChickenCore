package codechicken.lib.asm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

class InsnComparatorTest {

    @Test
    void methodComparisonUsesOwnerNameAndDescriptor() {
        MethodInsnNode first = new MethodInsnNode(Opcodes.INVOKESTATIC, "example/Owner", "call", "()V");
        MethodInsnNode same = new MethodInsnNode(Opcodes.INVOKESTATIC, "example/Owner", "call", "()V");
        MethodInsnNode different = new MethodInsnNode(Opcodes.INVOKESTATIC, "example/Other", "call", "()V");

        assertTrue(InsnComparator.insnEqual(first, same));
        assertFalse(InsnComparator.insnEqual(first, different));
    }

    @Test
    void variableComparisonSupportsWildcardIndices() {
        assertTrue(InsnComparator.varInsnEqual(new VarInsnNode(Opcodes.ALOAD, -1), new VarInsnNode(Opcodes.ALOAD, 2)));
        assertFalse(InsnComparator.varInsnEqual(new VarInsnNode(Opcodes.ALOAD, 1), new VarInsnNode(Opcodes.ALOAD, 2)));
    }
}
