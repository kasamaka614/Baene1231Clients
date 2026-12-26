package dev.ghost.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class GhostConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Boolean>>() {}.getType();
    private GhostConfig() {}

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("ghostclient.json");
    }

    public static void load() {
        try {
            Path path = file();
            if (!Files.exists(path)) return;
            try (Reader reader = Files.newBufferedReader(path)) {
                Map<String, Boolean> states = GSON.fromJson(reader, MAP_TYPE);
                if (states != null) GhostClient.MODULES.restore(states);
            }
        } catch (Exception exception) {
            System.err.println("[Ghost Client] Config load failed: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(GhostClient.MODULES.states(), writer);
            }
        } catch (Exception exception) {
            System.err.println("[Ghost Client] Config save failed: " + exception.getMessage());
        }
    }
}
