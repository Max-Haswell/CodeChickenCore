package codechicken.core.launch;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.Map;

import javax.swing.JEditorPane;
import javax.swing.JOptionPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import codechicken.core.asm.DelegatedTransformer;
import codechicken.core.asm.Tags;
import codechicken.core.asm.TweakTransformer;
import codechicken.lib.asm.ObfuscationEnvironment;
import codechicken.lib.config.ConfigFile;
import codechicken.lib.config.ConfigTag;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.versioning.DefaultArtifactVersion;
import cpw.mods.fml.common.versioning.VersionParser;
import cpw.mods.fml.relauncher.FMLInjectionData;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.MCVersion(CodeChickenCorePlugin.MINECRAFT_VERSION)
@IFMLLoadingPlugin.TransformerExclusions({ "codechicken.core.asm", "codechicken.obfuscator", "codechicken.lib.asm",
        "codechicken.lib.config", "codechicken.core.launch.FMLPluginInjector", "codechicken.core.launch.SizeParser" })
public class CodeChickenCorePlugin implements IFMLLoadingPlugin {

    /** Minecraft version targeted by this binary; changing it requires a Forge/MCP migration. */
    public static final String MINECRAFT_VERSION = "1.7.10";
    public static final String mcVersion = "[" + MINECRAFT_VERSION + "]";

    @Deprecated
    public static final String version = Tags.VERSION;

    public static ConfigFile config;
    public static File minecraftDir;
    public static String currentMcVersion;
    public static Logger logger = LogManager.getLogger("CodeChickenCore");

    public CodeChickenCorePlugin() {
        if (minecraftDir != null) return;
        minecraftDir = (File) FMLInjectionData.data()[6];
        currentMcVersion = (String) FMLInjectionData.data()[4];
        config = new ConfigFile(new File(minecraftDir, "config/CodeChickenCore.cfg"))
                .setComment("CodeChickenCore configuration file.");

        // FML skips its own deobfuscation transformer in a deobfuscated development
        // environment. Keep the MCP transformer enabled there by default so SRG-named
        // mod jars continue to work. Production remains opt-in; an explicit property
        // value always takes precedence over the environment default.
        boolean deobfuscate = shouldInjectDeobfPlugin(
                ObfuscationEnvironment.isObfuscated(),
                System.getProperty("ccc.dev.deobfuscate"));
        if (deobfuscate) {
            injectDeobfPlugin();
        }
    }

    static boolean shouldInjectDeobfPlugin(boolean obfuscated, String property) {
        return property == null ? !obfuscated : Boolean.parseBoolean(property);
    }

    @Override
    public String[] getASMTransformerClass() {
        versionCheck(mcVersion, "CodeChickenCore");
        return new String[] { "codechicken.lib.asm.ClassHeirachyManager", "codechicken.lib.asm.RedirectorTransformer" };
    }

    @Override
    public String getAccessTransformerClass() {
        if (Boolean.getBoolean("ccc.dev.runtimePublic")) {
            return "codechicken.core.asm.CodeChickenAccessTransformer";
        } else {
            return null;
        }
    }

    @Override
    public String getModContainerClass() {
        return "codechicken.core.asm.CodeChickenCoreModContainer";
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        ConfigTag checkRAM = CodeChickenCorePlugin.config.getTag("checks")
                .setComment("Configuration options for checking various requirements for a modpack.").useBraces();
        if (checkRAM.getTag("checkRAM")
                .setComment("If set to true, check RAM available for Minecraft before continuing to load")
                .getBooleanValue(false)) {
            systemCheck(checkRAM);
        }
        TweakTransformer.load();
        DelegatedTransformer.load();
    }

    private void injectDeobfPlugin() {
        FMLPluginInjector.injectDeobfPlugin(logger);
    }

    public static void versionCheck(String reqVersion, String mod) {
        String mcVersion = (String) FMLInjectionData.data()[4];
        if (!VersionParser.parseRange(reqVersion).containsVersion(new DefaultArtifactVersion(mcVersion))) {
            String err = "This version of " + mod + " does not support minecraft version " + mcVersion;
            logger.error(err);

            if (!GraphicsEnvironment.isHeadless()) {
                JEditorPane ep = new JEditorPane(
                        "text/html",
                        "<html>" + err
                                + "<br>Remove it from your coremods folder and check <a href=\"https://github.com/GTNewHorizons/CodeChickenCore\">here</a> for updates"
                                + "</html>");

                ep.setEditable(false);
                ep.setOpaque(false);
                ep.addHyperlinkListener(new HyperlinkListener() {

                    @Override
                    public void hyperlinkUpdate(HyperlinkEvent event) {
                        try {
                            if (event.getEventType().equals(HyperlinkEvent.EventType.ACTIVATED))
                                Desktop.getDesktop().browse(event.getURL().toURI());
                        } catch (Exception ignored) {}
                    }
                });

                JOptionPane.showMessageDialog(null, ep, "Fatal error", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
        }
    }

    /**
     * Parses a byte size such as {@code 512B}, {@code 2K}, or {@code 3GB}.
     *
     * @throws IllegalArgumentException if the input is null, empty, negative, malformed, or out of range
     */
    public static long parseSize(String text) {
        return SizeParser.parse(text);
    }

    public static String humanReadableByteCountBin(long bytes) {
        long absB = bytes == Long.MIN_VALUE ? Long.MAX_VALUE : Math.abs(bytes);
        if (absB < 1024) {
            return bytes + " B";
        }
        long value = absB;
        CharacterIterator ci = new StringCharacterIterator("KMGTPE");
        for (int i = 40; i >= 0 && absB > 0xfffccccccccccccL >> i; i -= 10) {
            value >>= 10;
            ci.next();
        }
        value *= Long.signum(bytes);
        return String.format("%.1f %cB", value / 1024.0, ci.current());
    }

    public static void systemCheck(ConfigTag checkRAM) {
        final long minBytes;
        try {
            minBytes = parseSize(
                    checkRAM.getTag("minRAM").setComment("Amount of RAM minimum this modpack needs to load")
                            .getValue("3GB"));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid minimum RAM setting: " + e.getMessage());
            FMLCommonHandler.instance().exitJava(-98, true);
            return;
        }
        if (Runtime.getRuntime().maxMemory() < minBytes) {
            String err = "You should have at least " + humanReadableByteCountBin(minBytes)
                    + " of RAM but you have only allocated "
                    + humanReadableByteCountBin(Runtime.getRuntime().maxMemory())
                    + ".";
            logger.error(err);

            JEditorPane ep = new JEditorPane(
                    "text/html",
                    "<html>" + err
                            + "<br>"
                            + checkRAM.getTag("modPack").setComment("Name of the modpack")
                                    .getValue("Unidentified ModPack")
                            + " seriously won't run without enough RAM. "
                            + checkRAM.getTag("wiki").setComment("Webpage describing RAM settings").getValue(
                                    "See <a href=\"https://downloadmoreram.com\">DownloadMoreRam.com</a> for details.")
                            + "<br>Recommended values are between "
                            + checkRAM.getTag("recRAM").setComment("Lower bound of recommended RAM").getValue("4GB")
                            + " and "
                            + checkRAM.getTag("recRAMUpper").setComment("Upper bound of recommended RAM")
                                    .getValue("6GB")
                            + ". Check your launcher's JVM arguments."
                            + "</html>");

            ep.setEditable(false);
            ep.setOpaque(false);
            ep.addHyperlinkListener(new HyperlinkListener() {

                @Override
                public void hyperlinkUpdate(HyperlinkEvent event) {
                    try {
                        if (event.getEventType().equals(HyperlinkEvent.EventType.ACTIVATED))
                            Desktop.getDesktop().browse(event.getURL().toURI());
                    } catch (Exception ignored) {}
                }
            });

            if (!GraphicsEnvironment.isHeadless())
                JOptionPane.showMessageDialog(null, ep, "lol nope", JOptionPane.ERROR_MESSAGE);
            FMLCommonHandler.instance().exitJava(-98, true);
        }
    }
}
