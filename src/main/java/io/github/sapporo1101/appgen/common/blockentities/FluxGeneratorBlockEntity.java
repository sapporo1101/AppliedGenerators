package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.RelativeSide;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.me.helpers.MachineSource;
import appeng.util.Platform;
import appeng.util.SettingsFrom;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.interfaces.IEnergyExtractor;
import io.github.sapporo1101.appgen.common.blocks.FluxGeneratorBlock;
import io.github.sapporo1101.appgen.menu.helper.DirectionSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public abstract class FluxGeneratorBlockEntity extends AENetworkedBlockEntity implements IGridTickable, IUpgradeableObject, IConfigurableObject, IEnergyExtractor {
    private final IUpgradeInventory upgrades;
    private final IConfigManager configManager;
    private final MachineSource source = new MachineSource(this);
    protected final DirectionSet outputSides = new DirectionSet(List.of());

    private double lastGeneratePerTick = 0;
    public boolean isOn = false;
    private YesNo lastRedstoneState = YesNo.UNDECIDED;
    public int pulse = 0;

    public <T extends FluxGeneratorBlock<?>> FluxGeneratorBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState, DeferredBlock<@NotNull T> block) {
        super(blockEntityType, pos, blockState);
        this.isOn = blockState.hasProperty(FluxGeneratorBlock.ACTIVE) && blockState.getValue(FluxGeneratorBlock.ACTIVE);
        this.getMainNode().setIdlePowerUsage(0F).setFlags(GridFlags.REQUIRE_CHANNEL).addService(IGridTickable.class, this);
        this.upgrades = UpgradeInventories.forMachine(block, 4, this::onUpgradeChanged);
        this.configManager = IConfigManager.builder(this::onConfigChanged).registerSetting(AGSettings.ME_EXPORT, YesNo.YES).registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE).build();
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateBlockEntity(this.shouldUpdateIsOn());
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return EnumSet.complementOf(EnumSet.of(orientation.getSide(RelativeSide.TOP)));
    }

    abstract long getBaseGeneratePerTick();

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        var sides = input.get(AGSingletons.DIRECTION_SET);
        if (sides != null) {
            this.outputSides.reload(sides.asList());
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder output, @Nullable Player player) {
        super.exportSettings(mode, output, player);
        if (mode == SettingsFrom.MEMORY_CARD) {
            output.set(AGSingletons.DIRECTION_SET, this.outputSides);
        }
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.upgrades.writeToNBT(output, "upgrades");
        this.configManager.writeToNBT(output);
        this.outputSides.save(output, "output_side");
    }

    @Override
    public void loadTag(ValueInput input) {
        super.loadTag(input);
        this.upgrades.readFromNBT(input, "upgrades");
        this.configManager.readFromNBT(input);
        this.outputSides.load(input, "output_side");
    }

    @Override
    public @Nullable InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }

        return super.getSubInventory(id);
    }

    private void onUpgradeChanged() {
        this.updateBlockEntity(shouldUpdateIsOn());
        this.saveChanges();
    }

    private void onConfigChanged() {
        this.pulse = 0;
        this.updateBlockEntity(shouldUpdateIsOn());
        this.saveChanges();
    }

    private void onRedstoneChanged(boolean redstoneState) {
        if (redstoneState && this.isPulseMode()) this.pulse++;
        this.updateBlockEntity(shouldUpdateIsOn());
        this.saveChanges();
    }

    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (ItemStack upgrade : this.upgrades) drops.add(upgrade);
    }

    public void clearContent() {
        super.clearContent();
        this.upgrades.clear();
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public TickingRequest getTickingRequest(IGridNode node) {
        this.updateBlockEntity(this.shouldUpdateIsOn());

        return new TickingRequest(TickRates.VibrationChamber, !this.isOn);
    }

    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (this.isPulseMode()) {
            if (this.pulse <= 0) return TickRateModulation.SLEEP;
            int ticks = Math.min(ticksSinceLastCall, this.pulse);
            this.pulse -= ticks;
            long newFE = ticks * this.getGeneratePerTick();
            final long sent = this.configManager.getSetting(AGSettings.ME_EXPORT) == YesNo.YES ? this.sendFEToNetwork(newFE) : this.sendFEToAdjacentBlock(newFE);
            this.lastGeneratePerTick = (double) sent / ticks;
            if (this.pulse <= 0) {
                this.updateBlockEntity(this.shouldUpdateIsOn());
                return TickRateModulation.SLEEP;
            } else {
                return sent > 0 ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
            }
        } else {
            long newFE = ticksSinceLastCall * this.getGeneratePerTick();
            final long sent = this.configManager.getSetting(AGSettings.ME_EXPORT) == YesNo.YES ? this.sendFEToNetwork(newFE) : this.sendFEToAdjacentBlock(newFE);
            this.lastGeneratePerTick = (double) sent / ticksSinceLastCall;
            return sent > 0 ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
        }
    }

    public boolean shouldUpdateIsOn() {
        boolean target = this.shouldEnabled() && !this.isPulseMode() || this.pulse > 0 && this.isPulseMode();
        boolean stateMatches = this.getBlockState().hasProperty(FluxGeneratorBlock.ACTIVE)
                && this.getBlockState().getValue(FluxGeneratorBlock.ACTIVE) == target;
        return this.isOn != target || !stateMatches;
    }

    public void updateBlockEntity(boolean condition) {
        if (!condition) return;
        this.markForUpdate();
        if (this.hasLevel()) {
            Platform.notifyBlocksOfNeighbors(this.level, this.worldPosition);
        }
        this.getMainNode().ifPresent((grid, node) -> {
            if (this.isOn) {
                grid.getTickManager().wakeDevice(node);
            } else {
                grid.getTickManager().sleepDevice(node);
                this.lastGeneratePerTick = 0;
            }
        });
    }

    public long getGeneratePerTick() {
        if (this.upgrades == null) {
            return this.getBaseGeneratePerTick();
        }
        int count = this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        return (this.getBaseGeneratePerTick() * (100L + count * 5L) + 50L) / 100L;
    }

    public long sendFEToNetwork(long amount) {
        return this.sendFEToNetwork(amount, this.getGridNode(), this.source);
    }

    private long sendFEToAdjacentBlock(long amount) {
        return this.sendFEToAdjacentBlock(amount, this.outputSides.asSet(), this.getBlockPos(), this.level);
    }

    public void updateRedstoneState() {
        if (level == null) return;

        final YesNo currentState = this.level.getBestNeighborSignal(this.worldPosition) != 0 ? YesNo.YES : YesNo.NO;
        if (this.lastRedstoneState != currentState) {
            this.lastRedstoneState = currentState;
            this.onRedstoneChanged(currentState == YesNo.YES);
        }
    }

    private boolean getRedstoneState() {
        if (this.lastRedstoneState == YesNo.UNDECIDED) this.updateRedstoneState();
        return this.lastRedstoneState == YesNo.YES;
    }

    public boolean shouldEnabled() {
        if (!upgrades.isInstalled(AEItems.REDSTONE_CARD)) return true;

        final RedstoneMode rs = this.configManager.getSetting(Settings.REDSTONE_CONTROLLED);
        if (rs == RedstoneMode.LOW_SIGNAL) return !this.getRedstoneState();
        if (rs == RedstoneMode.HIGH_SIGNAL) return this.getRedstoneState();
        return true;
    }

    public boolean isPulseMode() {
        return this.configManager.getSetting(Settings.REDSTONE_CONTROLLED) == RedstoneMode.SIGNAL_PULSE;
    }

    public double getLastGeneratePerTick() {
        return lastGeneratePerTick;
    }

    public Set<Direction> getOutputSides() {
        return this.outputSides.asSet();
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.configManager;
    }

    public static class FG1k extends FluxGeneratorBlockEntity {

        public FG1k(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_1K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 20;
        }
    }

    public static class FG4k extends FluxGeneratorBlockEntity {

        public FG4k(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_4K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 80;
        }
    }

    public static class FG16k extends FluxGeneratorBlockEntity {

        public FG16k(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_16K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 320;
        }
    }

    public static class FG64k extends FluxGeneratorBlockEntity {

        public FG64k(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_64K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 1_280;
        }
    }

    public static class FG256k extends FluxGeneratorBlockEntity {

        public FG256k(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_256K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 5_120;
        }
    }

    public static class FG1m extends FluxGeneratorBlockEntity {

        public FG1m(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_1M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 20_480;
        }
    }

    public static class FG4m extends FluxGeneratorBlockEntity {

        public FG4m(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_4M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 81_920;
        }
    }

    public static class FG16m extends FluxGeneratorBlockEntity {

        public FG16m(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_16M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 327_680;
        }
    }

    public static class FG64m extends FluxGeneratorBlockEntity {

        public FG64m(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_64M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 1_310_720;
        }
    }

    public static class FG256m extends FluxGeneratorBlockEntity {

        public FG256m(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
            super(blockEntityType, pos, blockState, AGSingletons.FLUX_GENERATOR_256M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 5_242_880;
        }
    }
}