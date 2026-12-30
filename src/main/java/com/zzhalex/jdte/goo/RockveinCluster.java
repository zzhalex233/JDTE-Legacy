package com.zzhalex.jdte.goo;

import com.zzhalex.jdte.Content;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public final class RockveinCluster extends BlockDirectional {
    public RockveinCluster() {
        super(Material.ROCK);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
        setHardness(4);
        setHarvestLevel("pickaxe", 1);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.byIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getIndex();
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float x, float y, float z,
                                            int meta, EntityLivingBase placer) {
        return getDefaultState().withProperty(FACING, side);
    }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        EnumFacing side = state.getValue(FACING);
        return new AxisAlignedBB(0.125, 0.125, 0.125, 0.875, 0.875, 0.875)
                .offset(-side.getXOffset() * 0.125, -side.getYOffset() * 0.125, -side.getZOffset() * 0.125);
    }

    @Override
    protected boolean canSilkHarvest() { return true; }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) { return Content.RAW_IRON; }

    @Override
    public int quantityDropped(Random random) { return 3 + random.nextInt(2); }
}
