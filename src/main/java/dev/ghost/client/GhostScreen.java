package dev.ghost.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GhostScreen extends Screen {
    private final List<Button> moduleButtons = new ArrayList<>();
    private int scroll;

    public GhostScreen() { super(Component.literal("GHOST CLIENT")); }

    @Override
    protected void init() {
        moduleButtons.clear();
        int left = width / 2 - 150;
        int top = 91;
        addRenderableWidget(Button.builder(Component.literal("16:9"), b -> GhostVisuals.applyAspect("16:9"))
                .bounds(width / 2 - 150, 55, 92, 22).build());
        addRenderableWidget(Button.builder(Component.literal("4:3"), b -> GhostVisuals.applyAspect("4:3"))
                .bounds(width / 2 - 50, 55, 92, 22).build());
        addRenderableWidget(Button.builder(Component.literal("SKY: " + GhostVisuals.skyName()), b -> {
            GhostVisuals.cycleSky();
            b.setMessage(Component.literal("SKY: " + GhostVisuals.skyName()));
        }).bounds(width / 2 + 50, 55, 100, 22).build());
        int index = 0;
        for (ClientModule module : GhostClient.MODULES.all()) {
            int row = index++;
            Button button = Button.builder(label(module), b -> {
                GhostClient.MODULES.toggle(module.id());
                b.setMessage(label(module));
            }).bounds(left, top + (row - scroll) * 25, 300, 21).build();
            moduleButtons.add(button);
            if (row >= scroll && row < scroll + 8) addRenderableWidget(button);
        }
        addRenderableWidget(Button.builder(Component.literal("CLOSE"), b -> onClose())
                .bounds(width / 2 - 50, height - 34, 100, 20).build());
    }

    private static Component label(ClientModule module) {
        return Component.literal((module.enabled() ? "§a[ON] " : "§7[OFF] ") + module.name()
                + "  §8· " + module.category());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.drawCenteredString(font, "§bG H O S T   C L I E N T  /  VISUAL ENGINE", width / 2, 22, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "40 Categories  •  Feature toggles  •  Scroll to browse", width / 2, 39, 0xFF9AA4B2);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "Scroll: mouse wheel  |  Config: auto-save", width / 2, height - 48, 0xFF808080);
        if (mouseY >= 91 && mouseY < height - 55) {
            int row = (mouseY - 91) / 25 + scroll;
            if (row >= 0 && row < GhostClient.MODULES.all().size()) {
                ClientModule module = GhostClient.MODULES.all().stream().skip(row).findFirst().orElse(null);
                if (module != null) graphics.drawCenteredString(font, module.description(), width / 2, height - 60, 0xFFC0C8D2);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, GhostClient.MODULES.all().size() - 8);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(verticalAmount)));
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
