package de.keycommand;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CommandConfig {
    public static final int SLOTS = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type TYPE = new TypeToken<Map<String, List<String>>>() {}.getType();

    private CommandConfig() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("keycommand.json");
    }

    public static List<String> get(int slot) {
        try (Reader r = Files.newBufferedReader(path())) {
            Map<String, List<String>> m = GSON.fromJson(r, TYPE);
            List<String> l = m == null ? null : m.get("slot" + slot);
            return l == null ? List.of() : l;
        } catch (Exception e) {
            return List.of();
        }
    }

    /** Befehle eines Slots als eine Zeile, getrennt mit " ; " (fuer das Eingabefeld). */
    public static String getAsLine(int slot) {
        return String.join(" ; ", get(slot));
    }

    public static void saveLines(List<String> lines) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            List<String> cmds = new ArrayList<>();
            for (String part : lines.get(i).split(";")) {
                if (!part.isBlank()) cmds.add(part.strip());
            }
            m.put("slot" + (i + 1), cmds);
        }
        try {
            Files.createDirectories(path().getParent());
            try (Writer w = Files.newBufferedWriter(path())) {
                GSON.toJson(m, w);
            }
        } catch (Exception ignored) {
        }
    }

    public static void writeDefaultsIfMissing() {
        if (Files.exists(path())) return;
        saveLines(List.of("/time set day", "/gamemode creative", "", "", ""));
    }
}
