package pl.enjoyer.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("enjoyervisuals.json");

    public static final String[] COLOR_NAMES = {"Czerwony", "Pomarańczowy", "Żółty", "Zielony", "Cyjan", "Niebieski", "Fioletowy", "Różowy", "Biały"};
    public static final int[] COLORS = {0xFFFF3B3B, 0xFFFF9A2E, 0xFFFFE62E, 0xFF3BFF6A, 0xFF2EF0FF, 0xFF3B6BFF, 0xFFA03BFF, 0xFFFF5CC8, 0xFFFFFFFF};
    public static final String[] SOUND_NAMES = {"Level up", "Orb", "Dzwonek", "Anvil", "Wither", "Wyłączony"};
    public static final String[] EFFECT_NAMES = {"Totem", "Ogień", "Serca", "Krytyk", "Dym", "Wyłączony"};
    public static final String[] RING_STYLES = {"Kręcące kółko", "Kropki", "Wyłączony"};

    public boolean infoHud = true;
    public int infoColor = 4;
    public boolean targetHud = true;
    public int targetColor = 0;
    public int targetRingStyle = 0;
    public float targetRingSpeed = 1.5f;
    public int targetX = 0, targetY = 0;
    public boolean viewModel = false;
    public float vmX = 0f, vmY = 0f, vmZ = 0f, vmScale = 1f;
    public int killSound = 0;
    public float killVolume = 1f;
    public int killEffect = 0;
    public boolean darkGui = true;

    public static Config I = new Config();

    public static void load() {
        try {
            if (Files.exists(FILE)) I = GSON.fromJson(Files.readString(FILE), Config.class);
            if (I == null) I = new Config();
        } catch (Exception e) { I = new Config(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(I)); } catch (Exception ignored) {}
    }
}
