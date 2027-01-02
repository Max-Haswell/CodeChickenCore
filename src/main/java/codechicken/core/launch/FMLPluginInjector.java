package codechicken.core.launch;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import org.apache.logging.log4j.Logger;

import codechicken.core.asm.MCPDeobfuscationTransformer;
import cpw.mods.fml.relauncher.CoreModManager;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/**
 * Compatibility adapter for the private coremod wrapper used by Forge 1.7.10.
 *
 * <p>
 * Forge does not expose a public API for adding an {@link IFMLLoadingPlugin} after coremod discovery. Keep the required
 * reflection in this class instead of spreading it through the bootstrap code. The signature and field checks make an
 * incompatible Forge installation fail with a useful error instead of an incidental reflection exception.
 * </p>
 */
final class FMLPluginInjector {

    private static final String WRAPPER_CLASS_NAME = "cpw.mods.fml.relauncher.CoreModManager$FMLPluginWrapper";
    private static final int DEOBF_PLUGIN_INDEX = 2;

    private FMLPluginInjector() {}

    static void injectDeobfPlugin(Logger logger) {
        try {
            injectDeobfPlugin();
        } catch (Exception e) {
            logger.error(
                    "Failed to inject FMLPluginWrapper for MCPDeobfuscation Transformer. "
                            + "The ccc.dev.deobfuscate option requires the Forge 1.7.10 coremod internals.",
                    e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void injectDeobfPlugin() throws Exception {
        Class<?> wrapperClass = Class.forName(WRAPPER_CLASS_NAME);
        Constructor<?> wrapperConstructor = wrapperClass.getDeclaredConstructor(
                String.class,
                IFMLLoadingPlugin.class,
                File.class,
                Integer.TYPE,
                String[].class);
        Field loadPluginsField = CoreModManager.class.getDeclaredField("loadPlugins");

        if (!Modifier.isStatic(loadPluginsField.getModifiers())
                || !List.class.isAssignableFrom(loadPluginsField.getType())) {
            throw new IllegalStateException("Unexpected CoreModManager.loadPlugins declaration");
        }

        wrapperConstructor.setAccessible(true);
        loadPluginsField.setAccessible(true);

        Object value = loadPluginsField.get(null);
        if (!(value instanceof List<?>)) {
            throw new IllegalStateException("CoreModManager.loadPlugins is not initialized");
        }

        List<Object> loadPlugins = (List<Object>) value;
        Object wrapper = wrapperConstructor.newInstance(
                "CCCDeobfPlugin",
                new MCPDeobfuscationTransformer.LoadPlugin(),
                null,
                Integer.valueOf(0),
                (Object) new String[0]);

        // Some launchers have fewer already-discovered plugins. Do not turn that into an
        // IndexOutOfBoundsException; the normal Forge path still inserts at index 2.
        loadPlugins.add(Math.min(DEOBF_PLUGIN_INDEX, loadPlugins.size()), wrapper);
    }
}
