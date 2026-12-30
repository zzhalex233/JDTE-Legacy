package com.zzhalex.jdte.upgrade;

import com.zzhalex.jdte.Content;
import com.zzhalex.justdirethings.common.tile.base.TileMachineBase;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/** A private attachment. Never expose upgrade slots to pipes or replace the machine's item handler. */
public final class MachineUpgrades extends ItemStackHandler implements ICapabilitySerializable<NBTTagCompound> {
    public static final int SLOTS = 4;
    @CapabilityInject(MachineUpgrades.class)
    private static Capability<MachineUpgrades> capability;

    private final TileMachineBase machine;
    private CapacityLimits base;

    MachineUpgrades(@Nullable TileMachineBase machine) {
        super(SLOTS);
        this.machine = machine;
    }

    public static void register() {
        CapabilityManager.INSTANCE.register(MachineUpgrades.class, new Capability.IStorage<MachineUpgrades>() {
            @Override
            public NBTBase writeNBT(Capability<MachineUpgrades> cap, MachineUpgrades data, EnumFacing side) {
                return data.serializeNBT();
            }

            @Override
            public void readNBT(Capability<MachineUpgrades> cap, MachineUpgrades data, EnumFacing side, NBTBase tag) {
                if (tag instanceof NBTTagCompound) data.deserializeNBT((NBTTagCompound) tag);
            }
        }, () -> new MachineUpgrades(null));
    }

    @Nullable
    static MachineUpgrades get(TileEntity tile) {
        return tile == null || tile.isInvalid() || capability == null ? null : tile.getCapability(capability, null);
    }

    @Override
    public boolean hasCapability(Capability<?> cap, EnumFacing side) {
        return cap != null && cap == capability;
    }

    @Override
    public <T> T getCapability(Capability<T> cap, EnumFacing side) {
        return hasCapability(cap, side) ? capability.cast(this) : null;
    }

    @Override
    public int getSlotLimit(int slot) { return 1; }

    private int countExcept(int excluded) {
        int count = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (i != excluded && !stacks.get(i).isEmpty()) count++;
        }
        return count;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Content.CAPACITY
                && countExcept(slot) < CapacityLimits.MAX_CARDS;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (stack.isEmpty() || (stack.getCount() == 1 && isItemValid(slot, stack))) {
            super.setStackInSlot(slot, stack);
        }
    }

    int install(ItemStack held, boolean creative) {
        int installed = 0;
        for (int i = 0; i < SLOTS && !held.isEmpty(); i++) {
            if (!stacks.get(i).isEmpty() || !isItemValid(i, held)) continue;
            ItemStack card = held.copy();
            card.setCount(1);
            stacks.set(i, card);
            if (!creative) held.shrink(1);
            installed++;
        }
        if (installed > 0) refresh();
        return installed;
    }

    @Override
    protected void onContentsChanged(int slot) {
        refresh();
    }

    private void refresh() {
        if (machine == null || machine.isInvalid() || machine.getWorld() == null || machine.getWorld().isRemote) return;
        int count = countExcept(-1);
        if (base == null && count > 0) base = CapacityLimits.capture(machine.getEnergyState(), machine.getFluidState());
        if (base != null) base.apply(machine.getEnergyState(), machine.getFluidState(), count);
        if (count == 0) base = null;
        machine.markDirtyClient();
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = super.serializeNBT();
        if (base != null) tag.setTag("Base", base.write());
        return tag;
    }

    @Override
    public void deserializeNBT(NBTTagCompound tag) {
        // Forge restores attachments before JDTL restores energy and fluid. Never resize the tanks here.
        NBTTagCompound slots = new NBTTagCompound();
        slots.setTag("Items", tag.getTagList("Items", 10));
        slots.setInteger("Size", SLOTS);
        super.deserializeNBT(slots);
        base = tag.hasKey("Base", 10) ? CapacityLimits.read(tag.getCompoundTag("Base")) : null;
    }

    void dropCards(World world, BlockPos pos) {
        // Drain before spawning entities. Do not recalculate or send an update for a disappearing tile.
        ItemStack[] cards = stacks.toArray(new ItemStack[0]);
        stacks.clear();
        for (ItemStack card : cards) {
            if (!card.isEmpty()) InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), card);
        }
    }
}
