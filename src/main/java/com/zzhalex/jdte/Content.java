package com.zzhalex.jdte;

import com.zzhalex.jdte.goo.RockmarrowGoo;
import com.zzhalex.jdte.goo.RockveinCluster;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class Content {
    private static final CreativeTabs TAB = new CreativeTabs(Tags.MOD_ID) {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(CAPACITY);
        }
    };

    public static final Item CATALYST = item("time_fluid_catalyst");
    public static final Item CAPACITY = item("capacity_upgrade");
    public static final Item RAW_IRON = item("raw_rockvein_iron");
    public static final Item INGOT = item("rockvein_iron_ingot");
    public static final Block GOO = block("rockmarrow_goo", new RockmarrowGoo());
    public static final Block CLUSTER = block("raw_rockvein_iron_cluster", new RockveinCluster());
    public static final Block IRON_BLOCK = block("rockvein_iron_block", new Block(Material.IRON)
            .setHardness(5.0F).setResistance(10.0F));

    private Content() {}

    private static Item item(String id) {
        return new Item().setRegistryName(JDTE.id(id)).setTranslationKey(Tags.MOD_ID + "." + id).setCreativeTab(TAB);
    }

    private static Block block(String id, Block block) {
        return block.setRegistryName(JDTE.id(id)).setTranslationKey(Tags.MOD_ID + "." + id).setCreativeTab(TAB);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        IRON_BLOCK.setHarvestLevel("pickaxe", 1);
        event.getRegistry().registerAll(GOO, CLUSTER, IRON_BLOCK);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(CATALYST, CAPACITY, RAW_IRON, INGOT);
        for (Block block : new Block[]{GOO, CLUSTER, IRON_BLOCK}) {
            event.getRegistry().register(new ItemBlock(block).setRegistryName(block.getRegistryName()));
        }
    }
}
