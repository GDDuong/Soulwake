package org.gdduong.soulwake.client.guis;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.gdduong.soulwake.screen.RevivalAltarScreenHandler;

public class RevivalAltarGUI extends AbstractContainerScreen<RevivalAltarScreenHandler> {

    public RevivalAltarGUI(RevivalAltarScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        this.titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("Revive"), button -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                    }
                })
                .bounds(this.leftPos + this.imageWidth / 2 - 50, this.topPos + 57, 100, 20)
                .build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractBackground(context, mouseX, mouseY, deltaTicks);
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int x1 = x0 + this.imageWidth;
        int y1 = y0 + this.imageHeight;
        int border = 0xFF7A4FD0;
        context.fill(x0, y0, x1, y1, 0xF0100A18);
        context.fill(x0, y0, x1, y0 + 1, border);
        context.fill(x0, y1 - 1, x1, y1, border);
        context.fill(x0, y0, x0 + 1, y1, border);
        context.fill(x1 - 1, y0, x1, y1, border);
    }
}
