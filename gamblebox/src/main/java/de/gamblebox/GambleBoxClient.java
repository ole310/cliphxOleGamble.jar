package de.gamblebox;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class GambleBoxClient implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("gamblebox");
    static Config config;
    /** Aeltester Eintrag zuerst. */
    static final List<PayParser.Payment> queue = new ArrayList<>();
    /** Test-Eintraege, bei denen nie wirklich gezahlt wird. */
    static final List<PayParser.Payment> tests = new ArrayList<>();

    private record Pending(String name, long deadline) {}
    private static final List<Pending> pending = new ArrayList<>();
    private static long lastAction;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.gamblebox.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new ConfigScreen());
            }
            pending.removeIf(p -> {
                if (System.currentTimeMillis() < p.deadline()) return false;
                say("§cKeine Zahlungsbestätigung für " + p.name() + "! Bitte im Chat prüfen.");
                return true;
            });
        });

        // Nur System-Nachrichten, kein normaler Spielerchat.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) onMessage(message.getString());
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(ClientCommandManager.literal("win").executes(ctx -> { win(); return 1; }));
            dispatcher.register(ClientCommandManager.literal("lose").executes(ctx -> { lose(); return 1; }));
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("gamblebox", "box"), (graphics, delta) -> {
            if (config.enabled && !(Minecraft.getInstance().screen instanceof ConfigScreen)) {
                Hud.draw(graphics, config, queue, config.offsetY, 4);
            }
        });
    }

    private static void onMessage(String line) {
        if (line.contains("You received $") || line.contains("You paid ")) LOG.info("PAY-Zeile: {}", line);

        PayParser.Payment paid = PayParser.parsePaid(line);
        if (paid != null) {
            for (int i = 0; i < pending.size(); i++) {
                if (pending.get(i).name().equalsIgnoreCase(paid.name())) {
                    pending.remove(i);
                    break;
                }
            }
            return;
        }

        PayParser.Payment p = PayParser.parseReceived(line);
        if (p == null || !config.enabled) return;
        if (!PayParser.inRange(p.amount(), config.min, config.max)) {
            say("§7Außerhalb Min/Max, nicht angezeigt: " + p.name() + " " + PayParser.pretty(p.amount()));
            return;
        }
        queue.add(p);
    }

    private static boolean tooFast() {
        long now = System.currentTimeMillis();
        if (now - lastAction < 800) return true;
        lastAction = now;
        return false;
    }

    private static void win() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (queue.isEmpty()) { say("§cKein offener Gamble."); return; }
        if (tooFast()) { say("§cZu schnell, bitte nochmal."); return; }
        PayParser.Payment p = queue.remove(0);
        if (tests.removeIf(t -> t == p)) {
            say("§eTest: würde senden /" + PayParser.payCommand(p));
            return;
        }
        pending.add(new Pending(p.name(), System.currentTimeMillis() + 5000));
        mc.player.connection.sendCommand(PayParser.payCommand(p));
    }

    private static void lose() {
        if (queue.isEmpty()) { say("§cKein offener Gamble."); return; }
        if (tooFast()) { say("§cZu schnell, bitte nochmal."); return; }
        PayParser.Payment p = queue.remove(0);
        tests.removeIf(t -> t == p);
        say("§aBehalten: " + PayParser.pretty(p.amount()) + " von " + p.name());
    }

    static void addTest() {
        PayParser.Payment p = new PayParser.Payment("cliphxOle", new java.math.BigDecimal("10000000"), false);
        queue.add(p);
        tests.add(p);
    }

    static void clear() {
        queue.clear();
        tests.clear();
    }

    static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("§d[Gamble]§r " + text), false);
    }
}
