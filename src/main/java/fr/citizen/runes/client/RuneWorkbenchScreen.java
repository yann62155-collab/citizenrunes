package fr.citizen.runes.client;

import fr.citizen.runes.menu.RuneWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class RuneWorkbenchScreen extends AbstractContainerScreen<RuneWorkbenchMenu> {
    public RuneWorkbenchScreen(RuneWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF211A2B);
        graphics.fill(x + 4, y + 4, x + imageWidth - 4, y + 70, 0xFF382A43);
        graphics.fill(x + 4, y + 73, x + imageWidth - 4, y + imageHeight - 4, 0xFF302638);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) drawSlot(graphics, x + 7 + col * 18, y + 83 + row * 18);
        }
        for (int col = 0; col < 9; col++) drawSlot(graphics, x + 7 + col * 18, y + 141);
        drawSlot(graphics, x + 43, y + 34);
        drawSlot(graphics, x + 79, y + 34);
        graphics.fill(x + 116, y + 35, x + 168, y + 54, 0xFF76552D);
        graphics.fill(x + 117, y + 36, x + 167, y + 53, 0xFFB88A42);
        graphics.drawCenteredString(font, Component.translatable("gui.citizenrunes.forge"), x + 142, y + 41, 0xFFFFFFFF);
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF120F18);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF806C88);
        graphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF302638);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFF0E5C8, false);
        graphics.drawString(font, Component.translatable("gui.citizenrunes.equipment"), 40, 20, 0xFFE7D8B8, false);
        graphics.drawString(font, Component.translatable("gui.citizenrunes.fragment"), 76, 20, 0xFFE7D8B8, false);
        graphics.drawString(font, Component.translatable("container.inventory"), inventoryLabelX, inventoryLabelY, 0xFFE7D8B8, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= leftPos + 116 && mouseX < leftPos + 168
                && mouseY >= topPos + 35 && mouseY < topPos + 54) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
