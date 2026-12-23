package de.gamblebox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public boolean enabled = true;
    public String min = "";
    public String max = "";
    public String title = "GAMBLE";
    public int preset = 0;
    public String background = "101018";
    public String border = "8A5CFF";
    public String titleColor = "B79CFF";
    public String nameColor = "FFFFFF";
    public String amountColor = "55FF7F";
    public int opacity = 80;
    public int scale = 100;
    public int offsetY = 6;

    /** Name, Hintergrund, Rahmen, Titel, Spielername, Betrag */
    public static final String[][] PRESETS = {
        {"Lila", "101018", "8A5CFF", "B79CFF", "FFFFFF", "55FF7F"},
        {"Neon", "001014", "00F0FF", "FF3DF2", "FFFFFF", "00FF9C"},
        {"Gold", "1A1200", "FFC400", "FFD94D", "FFF4C2", "FFC400"},
        {"Rot", "1A0404", "FF3B3B", "FF7A7A", "FFFFFF", "FFD166"},
        {"Hell", "F4F4F8", "3A3A55", "3A3A55", "101018", "0A7A35"},
    };

    public void applyPreset(int i) {
        preset = i % PRESETS.length;
        String[] p = PRESETS[preset];
        background = p[1];
        border = p[2];
        titleColor = p[3];
        nameColor = p[4];
        amountColor = p[5];
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("gamblebox.json");
    }

    public static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            GambleBoxClient.LOG.warn("Config konnte nicht geladen werden", e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException e) {
            GambleBoxClient.LOG.warn("Config konnte nicht gespeichert werden", e);
        }
    }
}
