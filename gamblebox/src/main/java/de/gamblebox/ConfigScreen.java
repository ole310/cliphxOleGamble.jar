package de.gamblebox;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public final class ConfigScreen extends Screen {
    private static final int TOP = 68, ROW = 22;
    private record Label(String text, int x, int y) {}
    private final List<Label> labels = new ArrayList<>();

    public ConfigScreen() {
        super(Component.literal("GambleBox"));
    }

    @Override
    protected void init() {
        labels.clear();
        Config c = GambleBoxClient.config;
        int left = width / 2 - 155, right = width / 2 + 5;

        amountField("Minimum", left, 0, c.min, v -> c.min = v);
        amountField("Maximum", left, 1, c.max, v -> c.max = v);
        field("Titel", left, 2, c.title, 24, v -> c.title = v);
        label("Design", left, 3);
        addRenderableWidget(Button.builder(Component.literal(Config.PRESETS[Math.floorMod(c.preset, Config.PRESETS.length)][0]), b -> {
            c.applyPreset(c.preset + 1);
            rebuildWidgets();
        }).bounds(left + 70, TOP + 3 * ROW, 80, 20).build());
        stepper("Deckkraft", left, 4, d -> c.opacity = Math.clamp(c.opacity + d * 10, 0, 100));
        stepper("Größe", left, 5, d -> c.scale = Math.clamp(c.scale + d * 10, 50, 250));

        hexField("Hintergrund", right, 0, c.background, v -> c.background = v);
        hexField("Rahmen", right, 1, c.border, v -> c.border = v);
        hexField("Titelfarbe", right, 2, c.titleColor, v -> c.titleColor = v);
        hexField("Namensfarbe", right, 3, c.nameColor, v -> c.nameColor = v);
        hexField("Betragfarbe", right, 4, c.amountColor, v -> c.amountColor = v);
        stepper("Von oben", right, 5, d -> c.offsetY = Math.clamp(c.offsetY + d * 4, 0, 200));

        int y = TOP + 6 * ROW + 6;
        addRenderableWidget(Button.builder(Component.literal(c.enabled ? "Mod: AN" : "Mod: AUS"), b -> {
            c.enabled = !c.enabled;
            rebuildWidgets();
        }).bounds(left, y, 74, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Test"), b -> GambleBoxClient.addTest())
                .bounds(left + 78, y, 74, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Liste leeren"), b -> GambleBoxClient.clear())
                .bounds(left + 156, y, 76, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(left + 236, y, 74, 20).build());
    }

    private void label(String text, int x, int row) {
        labels.add(new Label(text, x, TOP + row * ROW + 6));
    }

    private EditBox field(String name, int x, int row, String value, int max, Consumer<String> set) {
        label(name, x, row);
        EditBox box = new EditBox(font, x + 70, TOP + row * ROW, 80, 20, Component.literal(name));
        box.setMaxLength(max);
        box.setValue(value);
        box.setResponder(set);
        return addRenderableWidget(box);
    }

    private void amountField(String name, int x, int row, String value, Consumer<String> set) {
        EditBox box = field(name, x, row, value, 20, v -> {});
        box.setResponder(v -> {
            BigDecimal parsed = PayParser.parseAmount(v);
            boolean ok = v.isBlank() || parsed != null;
            box.setTextColor(ok ? 0xFFE0E0E0 : 0xFFFF5555);
            if (ok) set.accept(v);
        });
    }

    private void hexField(String name, int x, int row, String value, Consumer<String> set) {
        field(name, x, row, value, 6, set);
    }

    private void stepper(String name, int x, int row, IntConsumer change) {
        label(name, x, row);
        int y = TOP + row * ROW;
        addRenderableWidget(Button.builder(Component.literal("-"), b -> change.accept(-1)).bounds(x + 70, y, 38, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change.accept(1)).bounds(x + 112, y, 38, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (Label l : labels) g.drawString(font, l.text(), l.x(), l.y(), 0xFFFFFFFF, true);
        Config c = GambleBoxClient.config;
        List<PayParser.Payment> preview = GambleBoxClient.queue.isEmpty()
                ? List.of(new PayParser.Payment("cliphxOle", new BigDecimal("10000000"), false))
                : GambleBoxClient.queue;
        Hud.draw(g, c, preview, c.offsetY, 2);
    }

    @Override
    public void onClose() {
        GambleBoxClient.config.save();
        super.onClose();
    }

    @Override
    public void removed() {
        GambleBoxClient.config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
