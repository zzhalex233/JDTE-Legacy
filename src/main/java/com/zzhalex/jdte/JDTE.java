package com.zzhalex.jdte;

import com.zzhalex.jdte.goo.TileRockmarrowGoo;
import com.zzhalex.jdte.upgrade.MachineUpgrades;
import com.zzhalex.jdte.upgrade.UpgradeGuiHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION,
        dependencies = "required-after:justdirethings@[1.12.2-1.1.5,)")
public class JDTE {

    @Mod.Instance(Tags.MOD_ID)
    public static JDTE instance;

    public static ResourceLocation id(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MachineUpgrades.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new UpgradeGuiHandler());
        GameRegistry.registerTileEntity(TileRockmarrowGoo.class, id("rockmarrow_goo"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.addSmelting(Content.RAW_IRON, new ItemStack(Content.INGOT), 0.7F);
    }

}
