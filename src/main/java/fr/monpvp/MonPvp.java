package fr.monpvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class MonPvp implements ClientModInitializer {
    public static boolean showFps = true;
    public static boolean showPing = true;
    private boolean toucheAppuyee = false;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("monpvp", "main"));
        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.monpvp.panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_5, category));

        KeyMapping musicKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.monpvp.music", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Lecture directe de la touche : marche même si la case 5 de l'inventaire l'utilise aussi.
            boolean clic = false;
            while (key.consumeClick()) clic = true;
            boolean appui = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_5);
            if (client.screen == null && client.player != null && (clic || (appui && !toucheAppuyee))) {
                client.setScreen(new PanelScreen());
            }
            toucheAppuyee = appui;
            while (musicKey.consumeClick()) {
                String message = Musique.suivant();
                if (client.player != null) client.player.sendOverlayMessage(Component.literal(message));
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("monpvp", "hud"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;
            int y = 5;
            if (showFps) {
                graphics.text(client.font, "FPS : " + client.getFps(), 5, y, 0xFF55FF55);
                y += 12;
            }
            if (showPing && client.getConnection() != null) {
                PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
                if (info != null) {
                    graphics.text(client.font, "Ping : " + info.getLatency() + " ms", 5, y, 0xFFFFFF55);
                }
            }
        });
    }
}
