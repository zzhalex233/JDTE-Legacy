package com.zzhalex.jdte.client;

import com.zzhalex.jdte.Content;
import com.zzhalex.jdte.Tags;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : new Item[]{Content.CATALYST, Content.CAPACITY, Content.RAW_IRON, Content.INGOT,
                Item.getItemFromBlock(Content.CLUSTER), Item.getItemFromBlock(Content.GOO), Item.getItemFromBlock(Content.IRON_BLOCK)}) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        if (item == Content.CAPACITY) {
            event.getToolTip().add(TextFormatting.AQUA + I18n.format("jdte.tooltip.capacity"));
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("jdte.tooltip.install"));
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("jdte.tooltip.open"));
            event.getToolTip().add(TextFormatting.GOLD + I18n.format("jdte.tooltip.remove"));
        } else if (item == Content.CATALYST) {
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("jdte.tooltip.catalyst"));
        } else if (item == Item.getItemFromBlock(Content.GOO)) {
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("jdte.tooltip.revive"));
            event.getToolTip().add(TextFormatting.AQUA + I18n.format("jdte.tooltip.rockvein"));
        }
    }
}
