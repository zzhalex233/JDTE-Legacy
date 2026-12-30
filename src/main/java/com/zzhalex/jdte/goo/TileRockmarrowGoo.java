package com.zzhalex.jdte.goo;

import com.zzhalex.jdte.Content;
import com.zzhalex.justdirethings.config.JDTConfig;
import com.zzhalex.justdirethings.registry.ModContentBlocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static com.zzhalex.justdirethings.common.block.goo.BlockGooBlock.ALIVE;

public final class TileRockmarrowGoo extends TileEntity implements ITickable {
    private static final int INTERVAL = 20;
    private static final int DURATION = 400;
    // Zero denotes idle. Each face can finish a job even after the goo goes dormant.
    private final int[] remaining = new int[6];

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void update() {
        if (world.isRemote || (world.getTotalWorldTime() + pos.toLong()) % INTERVAL != 0) return;
        IBlockState goo = world.getBlockState(pos);
        if (goo.getBlock() != Content.GOO) return;
        boolean changed = false;
        for (EnumFacing side : EnumFacing.VALUES) {
            int i = side.getIndex();
            BlockPos target = pos.offset(side);
            if (!world.isBlockLoaded(target)) continue;
            if (world.getBlockState(target).getBlock() != ModContentBlocks.FERRICORE_BLOCK) {
                changed |= remaining[i] != 0;
                remaining[i] = 0;
                continue;
            }
            if (remaining[i] == 0) {
                if (goo.getValue(ALIVE)) {
                    remaining[i] = DURATION;
                    changed = true;
                }
                continue;
            }
            changed = true;
            remaining[i] = Math.max(0, remaining[i] - INTERVAL);
            if (remaining[i] != 0) continue;
            IBlockState output = Content.CLUSTER.getDefaultState().withProperty(RockveinCluster.FACING, side);
            if (!world.setBlockState(target, output, 3)) {
                remaining[i] = INTERVAL;
                continue;
            }
            world.playSound(null, target, SoundType.SLIME.getPlaceSound(), SoundCategory.BLOCKS, 0.6F, 0.85F);
            if (isInvalid() || world.getBlockState(pos).getBlock() != Content.GOO) return;
            if (goo.getValue(ALIVE) && JDTConfig.gooCanDie && world.rand.nextFloat() < JDTConfig.gooDeathChance) {
                goo = goo.withProperty(ALIVE, false);
                world.setBlockState(pos, goo, 3);
                world.playSound(null, pos, SoundType.SLIME.getBreakSound(), SoundCategory.BLOCKS, 1, 0.25F);
            }
        }
        if (changed) markDirty();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setIntArray("RockveinTicks", remaining.clone());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        int[] saved = tag.getIntArray("RockveinTicks");
        for (int i = 0; i < remaining.length; i++) {
            remaining[i] = i < saved.length ? Math.max(0, Math.min(saved[i], DURATION)) : 0;
        }
    }
}
