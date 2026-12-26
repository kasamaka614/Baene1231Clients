package dev.ghost.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class GhostClient implements ClientModInitializer {
    public static final String MOD_ID = "ghostclient";
    public static final ModuleRegistry MODULES = new ModuleRegistry();
    private static KeyMapping openMenu;
    private static double oldGamma = 0.5;
    private static int oldFov = 70;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        VisualEngineCatalog.register(MODULES);
        GhostConfig.load();
        AntiChat.register();
        KeyMapping.Category category = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.ghostclient.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new GhostScreen());
            }
            tickModules(client);
        });
    }

    private static void tickModules(Minecraft client) {
        if (client.player == null || client.options == null) return;

        if (MODULES.enabled("toggle_sprint")) {
            boolean moving = client.options.keyUp.isDown() || client.options.keyDown.isDown()
                    || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
            if (moving && !client.options.keyShift.isDown() && !client.player.isFallFlying()) {
                client.player.setSprinting(true);
            }
        }

        if (MODULES.enabled("fullbright")) {
            if (!MODULES.wasEnabled("fullbright")) oldGamma = client.options.gamma().get();
            client.options.gamma().set(1.0);
        } else if (MODULES.wasEnabled("fullbright")) {
            client.options.gamma().set(oldGamma);
        }

        if (MODULES.enabled("zoom")) {
            if (!MODULES.wasEnabled("zoom")) oldFov = client.options.fov().get();
            if (client.options.keyUse.isDown()) client.options.fov().set(30);
            else client.options.fov().set(oldFov);
        } else if (MODULES.wasEnabled("zoom")) {
            client.options.fov().set(oldFov);
        }

        MODULES.finishTick();
    }
}
