package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.config.YesNo;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedInvBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.items.materials.MaterialItem;
import appeng.me.helpers.MachineSource;
import appeng.util.Platform;
import appeng.util.SettingsFrom;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.AEItemDefinitionFilter;
import appeng.util.inv.filter.IAEItemFilter;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.interfaces.IEnergyExtractor;
import io.github.sapporo1101.appgen.common.blocks.SingularityGeneratorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public abstract class SingularityGeneratorBlockEntity extends AENetworkedInvBlockEntity implements IGridTickable, IUpgradeableObject, IConfigurableObject, IEnergyExtractor {
    public static final MaterialItem SINGULARITY = AEItems.SINGULARITY.asItem();

    private final InternalInventory inv = new AppEngInternalInventory(this, 1, 64, new AEItemDefinitionFilter(AEItems.SINGULARITY));
    private final InternalInventory invExt = new FilteredInternalInventory(this.inv, new SingularitySlotFilter());
    private final IUpgradeInventory upgrades;
    private final IConfigManager configManager;
    private final MachineSource source = new MachineSource(this);
    private final Set<Direction> outputSides = EnumSet.noneOf(Direction.class);

    private long generatableFE;
    private double lastGeneratePerTick = 0;
    public boolean isOn;

    public SingularityGeneratorBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState, SingularityGeneratorBlock<?> block) {
        super(blockEntityType, pos, blockState);
        this.isOn = blockState.hasProperty(SingularityGeneratorBlock.ACTIVE) && blockState.getValue(SingularityGeneratorBlock.ACTIVE);
        this.getMainNode().setIdlePowerUsage(0F).setFlags(GridFlags.REQUIRE_CHANNEL).addService(IGridTickable.class, this);
        this.upgrades = UpgradeInventories.forMachine(block, 4, this::upgradeSetChanged);
        this.configManager = IConfigManager.builder(this::onConfigChanged).registerSetting(AGSettings.ME_EXPORT, YesNo.YES).build();

        this.generatableFE = 0;
    }

    @Override
    public void onReady() {
        super.onReady();
        if (this.getGeneratableFE() <= 0 && !this.canEatFuel()) {
            this.updateActiveState(false);
        }
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        if (this.getGeneratableFE() > 0 || this.canEatFuel()) {
            this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        } else {
            this.lastGeneratePerTick = 0;
            this.updateActiveState(false);
        }
    }

    abstract long getBaseGeneratePerTick();

    abstract long getBaseFEPerSingularity();

    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        var nbt = input.get(AGSingletons.EXTRA_SETTING);
        if (nbt != null) {
            this.outputSides.clear();
            for (var side : nbt.getList("output_side", CompoundTag.TAG_STRING)) {
                this.outputSides.add(Direction.byName(side.getAsString()));
            }
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder output, @Nullable Player player) {
        super.exportSettings(mode, output, player);
        if (mode == SettingsFrom.MEMORY_CARD) {
            var nbt = new CompoundTag();
            var sides = new ListTag();
            for (var side : this.outputSides) {
                sides.add(StringTag.valueOf(side.getName()));
            }
            nbt.put("output_side", sides);
            output.set(AGSingletons.EXTRA_SETTING, nbt);
        }
    }

    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        this.upgrades.writeToNBT(data, "upgrades", registries);
        this.configManager.writeToNBT(data, registries);
        data.putLong("generatableFE", this.getGeneratableFE());
        var sides = new ListTag();
        for (var side : this.outputSides) {
            sides.add(StringTag.valueOf(side.getName()));
        }
        data.put("output_side", sides);
    }

    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        this.upgrades.readFromNBT(data, "upgrades", registries);
        this.setGeneratableFE(data.getLong("generatableFE"));
        this.configManager.readFromNBT(data, registries);
        this.outputSides.clear();
        if (data.contains("output_side")) {
            var list = data.getList("output_side", CompoundTag.TAG_STRING);
            for (var name : list) {
                this.outputSides.add(Direction.byName(name.getAsString()));
            }
        } else {
            this.outputSides.addAll(List.of(Direction.values()));
        }
    }

    @Nullable
    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return this.getInternalInventory();
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }

        return super.getSubInventory(id);
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.inv;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction facing) {
        return this.invExt;
    }

    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        if (this.getGeneratableFE() > 0 || this.canEatFuel()) {
            this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        } else {
            this.lastGeneratePerTick = 0;
            this.updateActiveState(false);
        }
    }

    private void upgradeSetChanged() {
        this.saveChanges();
    }

    private void onConfigChanged() {
        this.getMainNode().ifPresent((grid, node) -> {
            if (this.getGeneratableFE() > 0 || this.canEatFuel()) {
                grid.getTickManager().wakeDevice(node);
            } else {
                this.lastGeneratePerTick = 0;
                this.updateActiveState(false);
                grid.getTickManager().sleepDevice(node);
            }
        });
        this.saveChanges();
    }

    public boolean canEatFuel() {
        ItemStack stack = this.inv.getStackInSlot(0);
        if (!stack.isEmpty() && stack.is(SINGULARITY)) {
            return stack.getCount() > 0;
        }
        return false;
    }

    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (int index = 0; index < this.inv.size(); index++) {
            ItemStack stack = this.inv.getStackInSlot(index);
            if (!stack.isEmpty()) drops.add(stack);
        }
        for (ItemStack upgrade : this.upgrades) drops.add(upgrade);
    }

    public void clearContent() {
        super.clearContent();
        this.inv.clear();
        this.upgrades.clear();
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public TickingRequest getTickingRequest(IGridNode node) {
        if (this.getGeneratableFE() <= 0) {
            this.charge();
        }
        if (this.getGeneratableFE() <= 0) {
            this.updateActiveState(false);
        }

        return new TickingRequest(TickRates.VibrationChamber, this.getGeneratableFE() <= 0);
    }

    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (this.getGeneratableFE() <= 0) {
            this.charge();
            if (this.getGeneratableFE() <= 0) {
                this.lastGeneratePerTick = 0;
                this.updateActiveState(false);
                return TickRateModulation.SLEEP;
            }
        }

        long newFE = Math.min((long) ticksSinceLastCall * this.getGeneratePerTick(), this.getGeneratableFE());
        long sent = this.configManager.getSetting(AGSettings.ME_EXPORT) == YesNo.YES
                ? this.sendFEToNetwork(newFE)
                : this.sendFEToAdjacentBlock(newFE);
        this.lastGeneratePerTick = sent / (double) ticksSinceLastCall;

        if (this.getGeneratableFE() <= 0) {
            this.charge();
        }

        boolean hasFuel = this.getGeneratableFE() > 0;
        if (!hasFuel) {
            this.lastGeneratePerTick = 0;
            this.updateActiveState(false);
            return TickRateModulation.SLEEP;
        }

        this.updateActiveState(sent > 0);
        return sent > 0 ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
    }

    private void charge() {
        ItemStack stack = this.inv.getStackInSlot(0);
        if (!stack.isEmpty() && stack.is(SINGULARITY)) {
            if (stack.getCount() > 0) {
                this.setGeneratableFE(this.getGeneratableFE() + this.getFEPerSingularity());
                if (stack.getCount() <= 1) {
                    this.inv.setItemDirect(0, ItemStack.EMPTY);
                } else {
                    stack.shrink(1);
                    this.inv.setItemDirect(0, stack);
                }

                this.saveChanges();
            }
        }

        if (this.getGeneratableFE() > 0) {
            this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        }
    }

    private void updateActiveState(boolean active) {
        boolean stateMatches = this.getBlockState().hasProperty(SingularityGeneratorBlock.ACTIVE)
                && this.getBlockState().getValue(SingularityGeneratorBlock.ACTIVE) == active;
        if (this.isOn == active && stateMatches) {
            return;
        }
        this.isOn = active;
        if (this.level != null && !this.notLoaded()) {
            this.markForUpdate();
            Platform.notifyBlocksOfNeighbors(this.level, this.worldPosition);
        }
    }

    public long getGeneratableFE() {
        return this.generatableFE;
    }

    private void setGeneratableFE(long generatableFE) {
        this.generatableFE = generatableFE;
    }

    public long getGeneratePerTick() {
        if (this.upgrades == null) {
            return this.getBaseGeneratePerTick();
        }
        int count = this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        return (this.getBaseGeneratePerTick() * (100L + count * 5L) + 50L) / 100L;
    }

    public long getFEPerSingularity() {
        if (this.upgrades == null) {
            return this.getBaseFEPerSingularity();
        }
        int count = this.upgrades.getInstalledUpgrades(AEItems.ENERGY_CARD);
        return (this.getBaseFEPerSingularity() * (100L + count * 10L) + 50L) / 100L;
    }

    public long sendFEToNetwork(long amount) {
        long inserted = this.sendFEToNetwork(amount, this.getGridNode(), this.source);
        this.setGeneratableFE(Math.max(0, this.getGeneratableFE() - inserted));
        return inserted;
    }

    private long sendFEToAdjacentBlock(long amount) {
        long inserted = this.sendFEToAdjacentBlock(amount, this.outputSides, this.getBlockPos(), this.level);
        this.setGeneratableFE(Math.max(0, this.getGeneratableFE() - inserted));
        return inserted;
    }

    public double getLastGeneratePerTick() {
        return lastGeneratePerTick;
    }

    public Set<Direction> getOutputSides() {
        return this.outputSides;
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.configManager;
    }

    private static class SingularitySlotFilter implements IAEItemFilter {

        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return !inv.getStackInSlot(slot).is(SINGULARITY);
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return stack.is(SINGULARITY);
        }
    }

    public static class SG1k extends SingularityGeneratorBlockEntity {

        public SG1k(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG1k.class, SG1k::new, AGSingletons.SINGULARITY_GENERATOR_1K), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_1K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 50;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 2_000_000;
        }
    }

    public static class SG4k extends SingularityGeneratorBlockEntity {

        public SG4k(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG4k.class, SG4k::new, AGSingletons.SINGULARITY_GENERATOR_4K), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_4K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 200;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 4_000_000;
        }
    }

    public static class SG16k extends SingularityGeneratorBlockEntity {

        public SG16k(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG16k.class, SG16k::new, AGSingletons.SINGULARITY_GENERATOR_16K), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_16K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 800;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 8_000_000;
        }
    }

    public static class SG64k extends SingularityGeneratorBlockEntity {

        public SG64k(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG64k.class, SG64k::new, AGSingletons.SINGULARITY_GENERATOR_64K), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_64K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 3_200;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 16_000_000;
        }
    }

    public static class SG256k extends SingularityGeneratorBlockEntity {

        public SG256k(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG256k.class, SG256k::new, AGSingletons.SINGULARITY_GENERATOR_256K), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_256K);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 12_800;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 32_000_000;
        }
    }

    public static class SG1m extends SingularityGeneratorBlockEntity {

        public SG1m(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG1m.class, SG1m::new, AGSingletons.SINGULARITY_GENERATOR_1M), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_1M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 51_200;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 64_000_000;
        }
    }

    public static class SG4m extends SingularityGeneratorBlockEntity {

        public SG4m(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG4m.class, SG4m::new, AGSingletons.SINGULARITY_GENERATOR_4M), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_4M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 204_800;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 128_000_000;
        }
    }

    public static class SG16m extends SingularityGeneratorBlockEntity {

        public SG16m(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG16m.class, SG16m::new, AGSingletons.SINGULARITY_GENERATOR_16M), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_16M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 819_200;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 256_000_000;
        }
    }

    public static class SG64m extends SingularityGeneratorBlockEntity {

        public SG64m(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG64m.class, SG64m::new, AGSingletons.SINGULARITY_GENERATOR_64M), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_64M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 3_276_800;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 512_000_000;
        }
    }

    public static class SG256m extends SingularityGeneratorBlockEntity {

        public SG256m(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(SG256m.class, SG256m::new, AGSingletons.SINGULARITY_GENERATOR_256M), pos, blockState, AGSingletons.SINGULARITY_GENERATOR_256M);
        }

        @Override
        long getBaseGeneratePerTick() {
            return 13_107_200;
        }

        @Override
        long getBaseFEPerSingularity() {
            return 1_024_000_000;
        }
    }
}