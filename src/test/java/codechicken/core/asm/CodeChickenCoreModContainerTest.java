package codechicken.core.asm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CodeChickenCoreModContainerTest {

    @Test
    void metadataIdentifiesForkAndOriginalAuthors() {
        CodeChickenCoreModContainer container = new CodeChickenCoreModContainer();
        assertEquals(
                "Base common code for all chickenbones mods. Supporters: JBoyJr",
                container.getMetadata().description);
        assertEquals("Max_Haswell", container.getMetadata().getAuthorList());
        assertEquals("Original authors: ChickenBones, GTNH Team", container.getMetadata().credits);
        assertEquals("https://github.com/Max-Haswell/CodeChickenCore", container.getMetadata().url);
        assertEquals("/logo.png", container.getMetadata().logoFile);
    }
}
