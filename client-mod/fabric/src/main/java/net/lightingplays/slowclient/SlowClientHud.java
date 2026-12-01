package net.lightingplays.slowclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public final class SlowClientHud implements ClientModInitializer {
    private static boolean visible = true;
    private static KeyBinding toggleKey;
    private static HudConfig config;

    @Override
    public void onInitializeClient() {
        config = HudConfig.load();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.slowclient.toggle_hud",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "key.categories.misc"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                visible = !visible;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (visible) {
                renderHud(MinecraftClient.getInstance(), drawContext);
            }
        });
    }

    private static void renderHud(MinecraftClient client, DrawContext context) {
        if (client.player == null || client.world == null) return;

        int x = config.x;
        int y = config.y;
        int lineHeight = 12;
        int fps = client.getCurrentFps();
        String coords = String.format("XYZ  %.1f / %.1f / %.1f",
            client.player.getX(), client.player.getY(), client.player.getZ());
        String dimension = client.world.getRegistryKey().getValue().toString();
        String ping = "Ping  --";
        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = "Ping  " + entry.getLatency() + " ms";
        }

        java.util.List<String> lines = new java.util.ArrayList<>();
        lines.add("SLOWCLIENT");
        if (config.showFps) lines.add("FPS  " + fps);
        if (config.showCoordinates) lines.add(coords);
        if (config.showPing) lines.add(ping);
        if (config.showDimension) lines.add("World  " + dimension);

        if (lines.size() == 1) return;
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, client.textRenderer.getWidth(line));
        }
        int panelWidth = width + 18;
        int panelHeight = lines.size() * lineHeight + 12;
        context.fill(x, y, x + panelWidth, y + panelHeight, 0xB9101726);
        context.fill(x, y, x + 2, y + panelHeight, 0xFF38A6FF);
        context.fill(x + 2, y, x + panelWidth, y + 2, 0xFFFFD43B);

        int textY = y + 6;
        context.drawTextWithShadow(client.textRenderer,
            Text.literal(lines[0]).formatted(Formatting.BOLD, Formatting.AQUA), x + 8, textY, 0xFFFFFF);
        for (int i = 1; i < lines.length; i++) {
            textY += lineHeight;
            context.drawTextWithShadow(client.textRenderer, lines[i], x + 8, textY, 0xFFF4F7FF);
        }
    }
}
