package io.github.sapporo1101.appgen.common.parts;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartHost;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.api.util.AECableType;
import appeng.parts.AEBasePart;
import appeng.parts.PartModel;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.common.energy.ResonancePowerSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;

public abstract class ResonanceGeneratorPart extends AEBasePart {
    private final ResonancePowerSource powerSource;
    private final PartModel model;

    public ResonanceGeneratorPart(IPartItem<?> partItem, double multiplier, PartModel model) {
        super(partItem);
        this.model = model;
        this.powerSource = new ResonancePowerSource(multiplier, () -> {
            IPartHost host = this.getHost();
            if (host != null) host.markForUpdate();
        });
        this.getMainNode().setIdlePowerUsage(0).addService(IPassiveEnergyGenerator.class, powerSource);
    }

    public boolean isSuppressed() {
        return powerSource.isSuppressed();
    }

    @Override
    public IPartModel getStaticModels() {
        return model;
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(4, 4, 15, 12, 12, 16);
        bch.addBox(5, 5, 12, 11, 11, 15);
        bch.addBox(4, 4, 11, 12, 12, 12);
    }

    @Override
    public float getCableConnectionLength(AECableType cable) {
        return 5;
    }

    @Override
    public void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(powerSource.isSuppressed());
    }

    @Override
    public boolean readFromStream(RegistryFriendlyByteBuf data) {
        boolean redraw = super.readFromStream(data);
        powerSource.loadSuppressed(data.readBoolean());
        return redraw;
    }

    @Override
    public void writeVisualStateToNBT(CompoundTag data) {
        super.writeVisualStateToNBT(data);
        data.putBoolean("suppressed", powerSource.isSuppressed());
    }

    @Override
    public void readVisualStateFromNBT(CompoundTag data) {
        super.readVisualStateFromNBT(data);
        powerSource.loadSuppressed(data.getBoolean("suppressed"));
    }

    public static class Crystal extends ResonanceGeneratorPart {
        public static final PartModel MODEL = new PartModel(AppliedGenerators.id("part/crystal_resonance_generator"));

        public Crystal(IPartItem<?> partItem) {
            super(partItem, 1, MODEL);
        }
    }

    public static class Advanced extends ResonanceGeneratorPart {
        public static final PartModel MODEL = new PartModel(AppliedGenerators.id("part/advanced_resonance_generator"));

        public Advanced(IPartItem<?> partItem) {
            super(partItem, 2, MODEL);
        }
    }
}
