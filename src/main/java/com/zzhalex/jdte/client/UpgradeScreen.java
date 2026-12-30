package com.zzhalex.jdte.client;

import com.zzhalex.jdte.JDTE;
import com.zzhalex.jdte.upgrade.UpgradeContainer;
import com.zzhalex.justdirethings.common.tile.base.TileMachineBase;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import java.text.NumberFormat;
import java.util.Locale;

public final class UpgradeScreen extends GuiContainer {
    private static final ResourceLocation PANEL = JDTE.id("textures/gui/upgrades.png");
    private final TileMachineBase machine;
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.US);

    public UpgradeScreen(UpgradeContainer container) {
        super(container);
        machine = container.getMachine();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(PANEL);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("jdte.upgrades.title"), 9, 7, 0xE0F6FF);
        int count = 0;
        for (int i = 0; i < 4; i++) if (inventorySlots.getSlot(i).getHasStack()) count++;
        String multiplier = "x" + (1 << count);
        fontRenderer.drawString(multiplier, 166 - fontRenderer.getStringWidth(multiplier), 7, 0x7EF0C5);
        int fe = machine.getEnergyState().getCapacity();
        int fluid = machine.getFluidState().getCapacity();
        String limits = (fe > 0 ? numbers.format(fe) + " FE" : "")
                + (fe > 0 && fluid > 0 ? "   /   " : "") + (fluid > 0 ? numbers.format(fluid) + " mB" : "");
        fontRenderer.drawString(limits, (xSize - fontRenderer.getStringWidth(limits)) / 2, 53, 0xB2E7F0);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, 72, 0x404040);
    }
}
