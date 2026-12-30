package com.zzhalex.jdte.upgrade;

import com.zzhalex.jdte.client.UpgradeScreen;
import com.zzhalex.justdirethings.common.tile.base.TileMachineBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class UpgradeGuiHandler implements IGuiHandler {
    static final int ID = 0;

    @Override
    public UpgradeContainer getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (id != ID || !world.isBlockLoaded(pos)) return null;
        TileEntity tile = world.getTileEntity(pos);
        MachineUpgrades upgrades = MachineUpgrades.get(tile);
        if (!(tile instanceof TileMachineBase) || upgrades == null) return null;
        return new UpgradeContainer(player.inventory, (TileMachineBase) tile, upgrades);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        UpgradeContainer container = getServerGuiElement(id, player, world, x, y, z);
        return container == null ? null : new UpgradeScreen(container);
    }
}
