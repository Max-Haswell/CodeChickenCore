package codechicken.lib.asm;

import java.io.IOException;

import net.minecraft.launchwrapper.Launch;

/**
 * Detects the Minecraft naming environment without initializing the ASM mapping
 * classes. This class is deliberately independent of {@link ObfMapping} and
 * {@link ASMHelper}, whose static initializers can call back into each other
 * during coremod bootstrap.
 */
public final class ObfuscationEnvironment {

    private ObfuscationEnvironment() {}

    public static boolean isObfuscated() {
        if (Launch.classLoader == null) return true;
        try {
            return Launch.classLoader.getClassBytes("net.minecraft.world.World") == null;
        } catch (IOException ignored) {
            return true;
        }
    }
}
