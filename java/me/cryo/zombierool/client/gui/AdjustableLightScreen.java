package me.cryo.zombierool.client.gui;

import me.cryo.zombierool.block.system.AdjustableLight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class AdjustableLightScreen extends Screen {
    private final BlockPos pos;
    private int brightness;

    private AdjustableLightScreen(BlockPos pos, int brightness) {
        super(Component.translatable("block.zombierool.adjustable_light"));
        this.pos = pos;
        this.brightness = Math.max(0, Math.min(15, brightness));
    }

    public static void open(BlockPos pos, int brightness) {
        Minecraft.getInstance().setScreen(new AdjustableLightScreen(pos, brightness));
    }

    @Override protected void init() {
        int x = width / 2 - 120, y = height / 2 - 20;
        addRenderableWidget(new AbstractSliderButton(x, y, 240, 20, Component.empty(), brightness / 15.0) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Component.translatable("gui.zombierool.adjustable_light.level", brightness));
            }
            @Override protected void applyValue() {
                brightness = (int) Math.round(value * 15);
            }
        });
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            AdjustableLight.save(pos, brightness);
            onClose();
        }).bounds(x, y + 64, 116, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
            .bounds(x + 124, y + 64, 116, 20).build());
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 48, 0xFFFFFF);
        graphics.drawWordWrap(font, Component.translatable("gui.zombierool.adjustable_light.help"), width / 2 - 120, height / 2 + 8, 240, 0xBBBBBB);
    }

    @Override public boolean isPauseScreen() { return false; }
}
