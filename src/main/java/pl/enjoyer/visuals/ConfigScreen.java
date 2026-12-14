package pl.enjoyer.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private int tab = 0;
    private static final String[] TABS = {"Info HUD", "Target HUD", "ViewModel", "Kill", "Ekran"};

    public ConfigScreen(Screen parent) {
        super(Text.literal("EnjoyerVisuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.I;
        int left = width / 2 - 150;
        int tabW = 60;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((tab == i ? "§b" : "") + TABS[i]), b -> { tab = idx; clearAndInit(); })
                    .dimensions(left + i * tabW, 30, tabW, 18).build());
        }
        int y = 62;
        switch (tab) {
            case 0 -> {
                toggle(left, y, "Info HUD", () -> c.infoHud, v -> c.infoHud = v);
                cycle(left, y + 24, "Kolor", Config.COLOR_NAMES, () -> c.infoColor, v -> c.infoColor = v);
            }
            case 1 -> {
                toggle(left, y, "Target HUD", () -> c.targetHud, v -> c.targetHud = v);
                cycle(left, y + 24, "Kolor", Config.COLOR_NAMES, () -> c.targetColor, v -> c.targetColor = v);
                cycle(left, y + 48, "Kółko", Config.RING_STYLES, () -> c.targetRingStyle, v -> c.targetRingStyle = v);
                slider(left, y + 72, "Prędkość", 0.2, 5, () -> c.targetRingSpeed, v -> c.targetRingSpeed = (float) v);
                slider(left, y + 96, "Pozycja X", -200, 200, () -> c.targetX, v -> c.targetX = (int) v);
                slider(left, y + 120, "Pozycja Y", -150, 150, () -> c.targetY, v -> c.targetY = (int) v);
            }
            case 2 -> {
                toggle(left, y, "ViewModel", () -> c.viewModel, v -> c.viewModel = v);
                slider(left, y + 24, "X", -1, 1, () -> c.vmX, v -> c.vmX = (float) v);
                slider(left, y + 48, "Y", -1, 1, () -> c.vmY, v -> c.vmY = (float) v);
                slider(left, y + 72, "Z", -1.5, 1, () -> c.vmZ, v -> c.vmZ = (float) v);
                slider(left, y + 96, "Rozmiar", 0.3, 2, () -> c.vmScale, v -> c.vmScale = (float) v);
            }
            case 3 -> {
                cycle(left, y, "Dźwięk", Config.SOUND_NAMES, () -> c.killSound, v -> c.killSound = v);
                slider(left, y + 24, "Głośność", 0, 1, () -> c.killVolume, v -> c.killVolume = (float) v);
                cycle(left, y + 48, "Efekt", Config.EFFECT_NAMES, () -> c.killEffect, v -> c.killEffect = v);
            }
            case 4 -> toggle(left, y, "Ciemne GUI", () -> c.darkGui, v -> c.darkGui = v);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(width / 2 - 50, height - 40, 100, 20).build());
    }

    private void toggle(int x, int y, String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name + ": " + (get.get() ? "§aON" : "§cOFF")), b -> {
            set.accept(!get.get());
            b.setMessage(Text.literal(name + ": " + (get.get() ? "§aON" : "§cOFF")));
        }).dimensions(x, y, 300, 20).build());
    }

    private void cycle(int x, int y, String name, String[] opts, Supplier<Integer> get, Consumer<Integer> set) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name + ": " + opts[get.get()]), b -> {
            set.accept((get.get() + 1) % opts.length);
            b.setMessage(Text.literal(name + ": " + opts[get.get()]));
        }).dimensions(x, y, 300, 20).build());
    }

    private void slider(int x, int y, String name, double min, double max, Supplier<Number> get, DoubleConsumer set) {
        addDrawableChild(new SliderWidget(x, y, 300, 20, Text.empty(), (get.get().doubleValue() - min) / (max - min)) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal(name + ": " + String.format("%.2f", min + value * (max - min))));
            }
            @Override protected void applyValue() { set.accept(min + value * (max - min)); }
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Config.I.darkGui ? 0xF00B0B0F : 0x90000000);
        if (Config.I.darkGui) {
            ctx.fill(width / 2 - 160, 20, width / 2 + 160, height - 50, 0xFF15151B);
            ctx.fill(width / 2 - 160, 20, width / 2 + 160, 22, 0xFF3B6BFF);
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "§bEnjoyer§fVisuals", width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
