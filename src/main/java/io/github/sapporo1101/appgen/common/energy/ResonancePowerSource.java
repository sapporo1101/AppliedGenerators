package io.github.sapporo1101.appgen.common.energy;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.core.AEConfig;

public class ResonancePowerSource implements IPassiveEnergyGenerator {
    public static final double RATE_MULTIPLIER = 2;

    private final Runnable onChanged;
    private boolean suppressed;


    public ResonancePowerSource(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    @Override
    public double getRate() {
        return AEConfig.instance().getCrystalResonanceGeneratorRate() * RATE_MULTIPLIER;
    }

    @Override
    public boolean isSuppressed() {
        return suppressed;
    }

    @Override
    public void setSuppressed(boolean value) {
        if (suppressed != value) {
            suppressed = value;
            onChanged.run();
        }
    }

    public void loadSuppressed(boolean value) {
        suppressed = value;
    }
}
