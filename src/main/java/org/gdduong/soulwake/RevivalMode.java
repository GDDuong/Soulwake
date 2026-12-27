package org.gdduong.soulwake;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;
import java.util.Properties;

enum RevivalMode {
    AUTO, SINGLEPLAYER, MULTIPLAYER;

    static RevivalMode load() {
        var path = FabricLoader.getInstance().getConfigDir().resolve("soulwake.properties");
        try {
            if (Files.notExists(path)) {
                Files.writeString(path, "# AUTO, SINGLEPLAYER or MULTIPLAYER. Restart the server after editing.\nmode=AUTO\n");
            }
            var settings = new Properties();
            try (var input = Files.newBufferedReader(path)) {
                settings.load(input);
            }
            return valueOf(settings.getProperty("mode", "AUTO").strip().toUpperCase(Locale.ROOT));
        } catch (IOException | IllegalArgumentException error) {
            System.getLogger("Soulwake").log(System.Logger.Level.WARNING, "Using AUTO. Check " + path, error);
            return AUTO;
        }
    }

    boolean solo(MinecraftServer server) {
        return this == SINGLEPLAYER || (this == AUTO && server.isSingleplayer() && !server.isPublished());
    }
}
