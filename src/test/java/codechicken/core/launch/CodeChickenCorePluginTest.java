package codechicken.core.launch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CodeChickenCorePluginTest {

    @Test
    void enablesDeobfuscationByDefaultInDevelopment() {
        assertTrue(CodeChickenCorePlugin.shouldInjectDeobfPlugin(false, null));
    }

    @Test
    void leavesDeobfuscationOptInInProduction() {
        assertFalse(CodeChickenCorePlugin.shouldInjectDeobfPlugin(true, null));
    }

    @Test
    void explicitFalseOverridesDevelopmentDefault() {
        assertFalse(CodeChickenCorePlugin.shouldInjectDeobfPlugin(false, "false"));
    }

    @Test
    void explicitTrueOverridesProductionDefault() {
        assertTrue(CodeChickenCorePlugin.shouldInjectDeobfPlugin(true, "true"));
    }
}
