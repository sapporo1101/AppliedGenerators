package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.blockentity.networking.CrystalResonanceGeneratorBlockEntity;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.energy.ResonancePowerSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.state.BlockState;

public class AdvancedResonanceGeneratorBlockEntity extends CrystalResonanceGeneratorBlockEntity {
    private final ResonancePowerSource powerSource = new ResonancePowerSource(2, this::markForUpdate);

    public AdvancedResonanceGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(CrystalResonanceGeneratorBlockEntity.class, AdvancedResonanceGeneratorBlockEntity::new, AGSingletons.ADVANCED_RESONANCE_GENERATOR), pos, state);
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
    protected void saveVisualState(CompoundTag data) {
        super.saveVisualState(data);
        data.putBoolean("suppressed", powerSource.isSuppressed());
    }

    @Override
    protected void loadVisualState(CompoundTag data) {
        super.loadVisualState(data);
        powerSource.loadSuppressed(data.getBoolean("suppressed"));
    }
}
