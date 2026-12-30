package com.zzhalex.jdte.upgrade;

import com.zzhalex.justdirethings.common.tile.base.TileMachineBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.SlotItemHandler;

public final class UpgradeContainer extends Container {
    private final TileMachineBase machine;
    private final MachineUpgrades upgrades;

    UpgradeContainer(InventoryPlayer inventory, TileMachineBase machine, MachineUpgrades upgrades) {
        this.machine = machine;
        this.upgrades = upgrades;
        for (int i = 0; i < MachineUpgrades.SLOTS; i++) {
            addSlotToContainer(new CardSlot(upgrades, i, 44 + 24 * i, 27));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    public TileMachineBase getMachine() { return machine; }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        BlockPos pos = machine.getPos();
        return !machine.isInvalid() && !player.isSpectator() && player.capabilities.allowEdit
                && player.world == machine.getWorld() && player.world.isBlockLoaded(pos)
                && player.world.getTileEntity(pos) == machine && player.getDistanceSqToCenter(pos) <= 64
                && player.world.isBlockModifiable(player, pos);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < 0 || index >= inventorySlots.size() || !canInteractWith(player)) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (!slot.getHasStack() || !slot.canTakeStack(player)) return ItemStack.EMPTY;
        ItemStack source = slot.getStack();
        ItemStack original = source.copy();
        if (index < MachineUpgrades.SLOTS) {
            if (!mergeItemStack(source, MachineUpgrades.SLOTS, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else if (upgrades.install(source, false) == 0) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(player, source);
        return original;
    }

    private static final class CardSlot extends SlotItemHandler {
        CardSlot(MachineUpgrades handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        // Forge's default probes temporarily empty modifiable slots. That would truncate stored FE or fluid.
        @Override
        public boolean isItemValid(ItemStack stack) {
            return getItemHandler().isItemValid(getSlotIndex(), stack);
        }

        @Override
        public int getItemStackLimit(ItemStack stack) { return 1; }
    }
}
