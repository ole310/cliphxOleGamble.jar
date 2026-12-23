package de.gamblebox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public final class Hud {
    private Hud() {}

    static int color(String hex, int fallback, int alpha) {
        int rgb = fallback;
        if (hex != null && hex.matches("[0-9a-fA-F]{6}")) rgb = Integer.parseInt(hex, 16);
        return (alpha << 24) | rgb;
    }

    /** Oben mittig: erster Eintrag gross (der ist bei /win dran), dahinter die Warteschlange. */
    static void draw(GuiGraphics g, Config c, List<PayParser.Payment> list, int top, int maxRows) {
        if (list.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        int rows = Math.min(list.size(), maxRows);
        String title = list.size() > 1 ? c.title + " (" + list.size() + ")" : c.title;

        String[] names = new String[rows];
        String[] amounts = new String[rows];
        int width = Math.max(110, font.width(title));
        for (int i = 0; i < rows; i++) {
            PayParser.Payment p = list.get(i);
            names[i] = p.name() + " ";
            amounts[i] = PayParser.pretty(p.amount());
            width = Math.max(width, font.width(names[i] + amounts[i]));
        }
        width += 16;
        int height = 18 + rows * 11 + (rows > 1 ? 3 : 0);

        float scale = c.scale / 100f;
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() / 2f, top);
        g.pose().scale(scale, scale);

        int x = -width / 2;
        int bg = color(c.background, 0x101018, c.opacity * 255 / 100);
        int edge = color(c.border, 0x8A5CFF, 255);
        g.fill(x, 0, x + width, height, bg);
        g.fill(x, 0, x + width, 1, edge);
        g.fill(x, height - 1, x + width, height, edge);
        g.fill(x, 0, x + 1, height, edge);
        g.fill(x + width - 1, 0, x + width, height, edge);

        g.drawString(font, title, -font.width(title) / 2, 4, color(c.titleColor, 0xB79CFF, 255), false);
        int y = 15;
        for (int i = 0; i < rows; i++) {
            int alpha = i == 0 ? 255 : 150;
            int tx = -font.width(names[i] + amounts[i]) / 2;
            g.drawString(font, names[i], tx, y, color(c.nameColor, 0xFFFFFF, alpha), false);
            g.drawString(font, amounts[i], tx + font.width(names[i]), y, color(c.amountColor, 0x55FF7F, alpha), false);
            y += i == 0 ? 14 : 11;
        }
        g.pose().popMatrix();
    }
}
