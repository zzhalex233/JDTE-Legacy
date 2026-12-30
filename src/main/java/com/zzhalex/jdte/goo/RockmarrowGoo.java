package com.zzhalex.jdte.goo;

import com.zzhalex.justdirethings.common.block.goo.BlockGooBlock;
import com.zzhalex.justdirethings.registry.ModContentBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static com.zzhalex.justdirethings.common.block.goo.BlockGooBlock.ALIVE;

public final class RockmarrowGoo extends Block implements ITileEntityProvider {
    public RockmarrowGoo() {
        super(Material.CLAY);
        setHardness(2);
        setResistance(2);
        setSoundType(SoundType.SLIME);
        setDefaultState(blockState.getBaseState().withProperty(ALIVE, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, ALIVE);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(ALIVE) ? 1 : 0;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(ALIVE, (meta & 1) != 0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileRockmarrowGoo();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        ItemStack food = player.getHeldItem(hand);
        if (state.getValue(ALIVE) || !((BlockGooBlock) ModContentBlocks.GOO_BLOCK_TIER1).validRevivalItem(food)) {
            return false;
        }
        if (!world.isRemote && world.setBlockState(pos, state.withProperty(ALIVE, true), 3)) {
            if (!player.capabilities.isCreativeMode) food.shrink(1);
            world.playSound(null, pos, SoundType.SLIME.getPlaceSound(), SoundCategory.BLOCKS, 1, 0.5F);
        }
        return true;
    }
}
