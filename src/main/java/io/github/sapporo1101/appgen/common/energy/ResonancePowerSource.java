package io.github.sapporo1101.appgen.common.energy;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.core.AEConfig;

public class ResonancePowerSource implements IPassiveEnergyGenerator {
    private final double rateMultiplier;
    private final Runnable onChanged;
    private boolean suppressed;


    public ResonancePowerSource(double rateMultiplier, Runnable onChanged) {
        this.rateMultiplier = rateMultiplier;
        this.onChanged = onChanged;
    }

    @Override
    public double getRate() {
        return AEConfig.instance().getCrystalResonanceGeneratorRate() * rateMultiplier;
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
