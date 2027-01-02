package net.elyetti.galacticraft.client.screen;

import net.elyetti.galacticraft.menu.MachineStatusMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MachineStatusScreen extends AbstractContainerScreen<MachineStatusMenu> {
    public MachineStatusScreen(MachineStatusMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 190;
        this.imageHeight = 112;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xFF171D29);
        graphics.fill(left + 6, top + 6, left + imageWidth - 6, top + 30, 0xFF26384B);

        if (menu.isLaunchPad()) {
            graphics.fill(left + 10, top + 48, left + imageWidth - 10, top + 60, 0xFF303B49);
            graphics.fill(left + 10, top + 48,
                    left + 10 + (int) ((imageWidth - 20) * menu.getFuelPercent() / 100.0F),
                    top + 60, 0xFFE0A33B);
        } else {
            graphics.fill(left + 10, top + 48, left + imageWidth - 10, top + 60, 0xFF303B49);
            graphics.fill(left + 10, top + 48,
                    left + 10 + (int) ((imageWidth - 20) * menu.getEnergyPercent() / 100.0F),
                    top + 60, 0xFF35B6D6);
            if (menu.isOxygenGenerator()) {
                graphics.fill(left + 10, top + 78, left + imageWidth - 10, top + 90, 0xFF303B49);
                graphics.fill(left + 10, top + 78,
                        left + 10 + (int) ((imageWidth - 20) * menu.getOxygenPercent() / 100.0F),
                        top + 90, 0xFF63C98B);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 14, 0xFFFFFF, false);
        if (menu.isLaunchPad()) {
            graphics.drawString(font, Component.translatable("screen.galacticraft.fuel",
                    menu.getFuelStored(), menu.getFuelCapacity(), menu.getFuelPercent()), 10, 36, 0xDCE7F2, false);
            graphics.drawString(font, Component.translatable(menu.hasRocketLoaded()
                    ? "screen.galacticraft.rocket_installed" : "screen.galacticraft.rocket_missing"),
                    10, 70, menu.hasRocketLoaded() ? 0x63C98B : 0xE0A33B, false);
        } else {
            graphics.drawString(font, Component.translatable("screen.galacticraft.energy",
                    menu.getEnergyStored(), menu.getEnergyCapacity(), menu.getEnergyPercent()), 10, 36, 0xDCE7F2, false);
            if (menu.isOxygenGenerator()) {
                graphics.drawString(font, Component.translatable("screen.galacticraft.oxygen",
                        menu.getOxygenStored(), menu.getOxygenCapacity(), menu.getOxygenPercent()),
                        10, 66, 0xDCE7F2, false);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
