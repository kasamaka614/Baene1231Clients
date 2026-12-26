package dev.ghost.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;

public final class GhostVisuals {
    private static int skyPreset = 0;
    private static final String[] SKY_NAMES = {"VANILLA", "PURPLE", "CYAN", "SUNSET", "MIDNIGHT"};
    private static final Vec3[] SKY_COLORS = {
            new Vec3(0.0, 0.0, 0.0),
            new Vec3(0.42, 0.20, 0.72),
            new Vec3(0.12, 0.62, 0.78),
            new Vec3(0.92, 0.36, 0.16),
            new Vec3(0.035, 0.045, 0.12)
    };

    private GhostVisuals() {}

    public static int skyPreset() { return skyPreset; }
    public static String skyName() { return SKY_NAMES[skyPreset]; }
    public static void cycleSky() { skyPreset = (skyPreset + 1) % SKY_NAMES.length; }

    public static Vec3 tintSky(Vec3 original) {
        if (!GhostClient.MODULES.enabled("custom_sky") || skyPreset == 0) return original;
        Vec3 tint = SKY_COLORS[skyPreset];
        return new Vec3(
                clamp(original.x * 0.28 + tint.x * 0.72),
                clamp(original.y * 0.28 + tint.y * 0.72),
                clamp(original.z * 0.28 + tint.z * 0.72));
    }

    private static double clamp(double value) { return Math.max(0.0, Math.min(1.0, value)); }

    public static void renderRainbowHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!GhostClient.MODULES.enabled("rainbow_hud") || client.options.hideGui) return;
        int width = client.getWindow().getGuiScaledWidth();
        int y = 2;
        int segments = Math.max(1, width / 3);
        double phase = System.currentTimeMillis() / 850.0;
        for (int i = 0; i < segments; i++) {
            float hue = (float) ((phase + (double) i / segments) % 1.0);
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.9f, 1.0f);
            int x0 = i * width / segments;
            int x1 = (i + 1) * width / segments;
            graphics.fill(x0, y, x1, y + 3, 0xFF000000 | (rgb & 0xFFFFFF));
        }
    }

    public static void applyAspect(String aspect) {
        Minecraft client = Minecraft.getInstance();
        var window = client.getWindow();
        int displayWidth = window.getScreenWidth();
        int displayHeight = window.getScreenHeight();
        int maxWidth = Math.min(displayWidth, 1600);
        int maxHeight = Math.min(displayHeight, 1000);
        double ratio = aspect.equals("4:3") ? 4.0 / 3.0 : 16.0 / 9.0;
        int width = maxWidth;
        int height = (int) Math.round(width / ratio);
        if (height > maxHeight) {
            height = maxHeight;
            width = (int) Math.round(height * ratio);
        }
        window.setWindowed(width, height);
    }
}
