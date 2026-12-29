package com.rogueion.riven;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings from config/riven.properties. */
public record RivenConfig(int maxOres, boolean requireSneak, boolean ripple) {
    static final RivenConfig DEFAULT = new RivenConfig(64, false, true);

    private static final String DEFAULTS = """
            # Riven settings. Restart the game to apply changes.

            # The most ores one split can break, counting the one you mined.
            max_ores=64

            # false: veins always split, and holding sneak mines just one ore.
            # true: veins only split while you hold sneak.
            require_sneak=false

            # true: the vein splits outward in a quick ripple.
            # false: the whole vein breaks at once.
            ripple=true
            """;

    static RivenConfig load(Path folder) {
        Path path = folder.resolve("riven.properties");
        Properties properties = new Properties();

        try {
            if (!Files.exists(path)) {
                Files.createDirectories(folder);
                Files.writeString(path, DEFAULTS);
            }
            try (Reader reader = Files.newBufferedReader(path)) {
                properties.load(reader);
            }
        } catch (IOException | IllegalArgumentException e) {
            Riven.LOGGER.warn("Could not read riven.properties, using defaults", e);
        }

        return new RivenConfig(
                maxOres(properties),
                bool(properties, "require_sneak", DEFAULT.requireSneak()),
                bool(properties, "ripple", DEFAULT.ripple()));
    }

    private static int maxOres(Properties properties) {
        String value = properties.getProperty("max_ores", String.valueOf(DEFAULT.maxOres())).trim();
        try {
            return Math.clamp(Integer.parseInt(value), 1, 1024);
        } catch (NumberFormatException e) {
            Riven.LOGGER.warn("Invalid max_ores \"{}\" in riven.properties, using {}", value, DEFAULT.maxOres());
            return DEFAULT.maxOres();
        }
    }

    private static boolean bool(Properties properties, String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, String.valueOf(fallback)).trim());
    }
}
