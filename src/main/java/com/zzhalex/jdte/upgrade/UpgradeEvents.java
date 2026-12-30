package com.zzhalex.jdte.upgrade;

import com.zzhalex.jdte.Content;
import com.zzhalex.jdte.JDTE;
import com.zzhalex.jdte.Tags;
import com.zzhalex.justdirethings.api.event.MachineRemovingEvent;
import com.zzhalex.justdirethings.common.tile.base.TileAdvancedMachine;
import com.zzhalex.justdirethings.common.tile.base.TileMachineBase;
import com.zzhalex.justdirethings.common.tile.machine.TileEnergyTransmitter;
import com.zzhalex.justdirethings.common.tile.machine.TileFluidCollector;
import com.zzhalex.justdirethings.common.tile.machine.TileFluidGenerator;
import com.zzhalex.justdirethings.common.tile.machine.TileFluidPlacer;
import com.zzhalex.justdirethings.common.tile.machine.TileGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class UpgradeEvents {
    private UpgradeEvents() {}

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<TileEntity> event) {
        TileEntity tile = event.getObject();
        // Called during the TileEntity constructor, before the subclass initializes its stores.
        if (tile instanceof TileMachineBase && (tile instanceof TileAdvancedMachine
                || tile instanceof TileFluidCollector || tile instanceof TileFluidPlacer
                || tile instanceof TileGenerator || tile instanceof TileFluidGenerator
                || tile instanceof TileEnergyTransmitter)) {
            event.addCapability(JDTE.id("upgrades"), new MachineUpgrades((TileMachineBase) tile));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void interact(PlayerInteractEvent.RightClickBlock event) {
        EntityPlayer player = event.getEntityPlayer();
        ItemStack held = event.getItemStack();
        if (!player.isSneaking() || player.isSpectator() || event.getHand() != EnumHand.MAIN_HAND
                || event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY) return;
        if (held.isEmpty() ? !player.getHeldItemOffhand().isEmpty() : held.getItem() != Content.CAPACITY) return;

        World world = event.getWorld();
        BlockPos pos = event.getPos();
        if (!player.capabilities.allowEdit || !world.isBlockModifiable(player, pos)) return;
        MachineUpgrades upgrades = MachineUpgrades.get(world.getTileEntity(pos));
        if (upgrades == null) return;
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
        if (world.isRemote) return;
        if (held.isEmpty()) {
            player.openGui(JDTE.instance, UpgradeGuiHandler.ID, world, pos.getX(), pos.getY(), pos.getZ());
        } else {
            int count = upgrades.install(held, player.capabilities.isCreativeMode);
            player.sendStatusMessage(new TextComponentTranslation(
                    count == 0 ? "jdte.upgrades.full" : "jdte.upgrades.installed", count), true);
        }
    }

    @SubscribeEvent
    public static void onRemoving(MachineRemovingEvent event) {
        MachineUpgrades upgrades = MachineUpgrades.get(event.getTile());
        if (upgrades != null) upgrades.dropCards(event.getWorld(), event.getPos());
    }
}
