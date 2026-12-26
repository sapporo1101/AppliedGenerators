package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.blockentity.networking.CrystalResonanceGeneratorBlockEntity;
import io.github.sapporo1101.appgen.common.energy.ResonancePowerSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class AdvancedResonanceGeneratorBlockEntity extends CrystalResonanceGeneratorBlockEntity {
    private final ResonancePowerSource powerSource = new ResonancePowerSource(2, this::markForUpdate);

    public AdvancedResonanceGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        getMainNode().addService(IPassiveEnergyGenerator.class, powerSource);
    }

    @Override
    public boolean isSuppressed() {
        return powerSource.isSuppressed();
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(powerSource.isSuppressed());
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        super.readFromStream(data);
        powerSource.loadSuppressed(data.readBoolean());
        return false;
    }

    @Override
    protected void saveVisualState(ValueOutput data) {
        super.saveVisualState(data);
        data.putBoolean("suppressed", powerSource.isSuppressed());
    }

    @Override
    protected void loadVisualState(ValueInput data) {
        super.loadVisualState(data);
        powerSource.loadSuppressed(data.getBooleanOr("suppressed", false));
    }
}

