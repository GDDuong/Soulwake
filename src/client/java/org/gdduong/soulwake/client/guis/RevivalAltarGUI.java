package org.gdduong.soulwake.client.guis;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class RevivalAltarGUI extends Screen {

    public RevivalAltarGUI() {
        super(Text.literal("Revival Altar"));
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Revive"),
                button -> {
                    System.out.println("Clicked!");
                }
        ).dimensions(width / 2 - 50, height / 2, 100, 20).build());
    }
}