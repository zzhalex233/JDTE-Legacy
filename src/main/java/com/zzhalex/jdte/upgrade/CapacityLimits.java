package com.zzhalex.jdte.upgrade;

import com.zzhalex.justdirethings.common.tile.base.MachineEnergyState;
import com.zzhalex.justdirethings.common.tile.base.MachineFluidState;
import net.minecraft.nbt.NBTTagCompound;

/** JDTL persists effective limits, so keep the original limits separately while cards are installed. */
final class CapacityLimits {
    static final int MAX_CARDS = 3;
    private final int energy, receive, extract, fluid;

    private CapacityLimits(int energy, int receive, int extract, int fluid) {
        this.energy = energy;
        this.receive = receive;
        this.extract = extract;
        this.fluid = fluid;
    }

    static CapacityLimits capture(MachineEnergyState energy, MachineFluidState fluid) {
        return new CapacityLimits(energy.getCapacity(), energy.getMaxReceive(), energy.getMaxExtract(), fluid.getCapacity());
    }

    static CapacityLimits read(NBTTagCompound tag) {
        return new CapacityLimits(tag.getInteger("Energy"), tag.getInteger("Receive"),
                tag.getInteger("Extract"), tag.getInteger("Fluid"));
    }

    NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Energy", energy);
        tag.setInteger("Receive", receive);
        tag.setInteger("Extract", extract);
        tag.setInteger("Fluid", fluid);
        return tag;
    }

    static int scale(int base, int cards) {
        long value = (long) base << Math.min(MAX_CARDS, Math.max(0, cards));
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, value));
    }

    void apply(MachineEnergyState fe, MachineFluidState tank, int cards) {
        fe.setCapacity(scale(energy, cards));
        fe.setMaxReceive(scale(receive, cards));
        fe.setMaxExtract(scale(extract, cards));
        tank.setCapacity(scale(fluid, cards));
    }
}
