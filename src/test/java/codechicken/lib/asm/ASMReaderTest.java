package codechicken.lib.asm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.IincInsnNode;

class ASMReaderTest {

    @Test
    void readsBothIincOperands() {
        String resource = "list test\nILOAD 1\nIINC 1 -2\nRETURN\n";
        Map<String, ASMBlock> blocks = ASMReader.loadResource(
                new ByteArrayInputStream(resource.getBytes(StandardCharsets.UTF_8)),
                "test.asm");

        IincInsnNode instruction = (IincInsnNode) blocks.get("test").list.get(1);
        assertEquals(1, instruction.var);
        assertEquals(-2, instruction.incr);
    }

    @Test
    void closesInputWhenReadingFails() {
        class FailingInput extends InputStream {
            boolean closed;

            @Override
            public int read() throws IOException {
                throw new IOException("expected");
            }

            @Override
            public void close() {
                closed = true;
            }
        }

        FailingInput input = new FailingInput();
        assertThrows(RuntimeException.class, () -> ASMReader.loadResource(input, "failing.asm"));
        assertTrue(input.closed);
    }
}
