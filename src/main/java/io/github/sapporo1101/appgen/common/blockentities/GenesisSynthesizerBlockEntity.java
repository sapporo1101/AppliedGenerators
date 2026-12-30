package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.config.*;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.RelativeSide;
import appeng.api.stacks.*;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.helpers.externalstorage.GenericStackInv;
import appeng.util.ConfigManager;
import appeng.util.SettingsFrom;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.AEItemFilters;
import appeng.util.inv.filter.IAEItemFilter;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.interfaces.IItemExtractor;
import io.github.sapporo1101.appgen.common.blocks.GenesisSynthesizerBlock;
import io.github.sapporo1101.appgen.recipe.GenesisSynthesizerRecipe;
import io.github.sapporo1101.appgen.recipe.GenesisSynthesizerRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class GenesisSynthesizerBlockEntity extends AENetworkedPoweredBlockEntity implements IGridTickable, IUpgradeableObject, IConfigurableObject, IItemExtractor {

    public static final long POWER_MAXIMUM_AMOUNT = 10_000_000;
    public static final int MAX_PROGRESS = 200;
    public static final int MAX_CRYSTAL_TANK = 1000;
    private static final int WORKING_GRACE_TICKS = 5;

    private final InternalInventory inputInv = new AppEngInternalInventory(this, 9, 64, new RestrictItemFilter(AGSingletons.EMBER_CRYSTAL_CHARGED));
    private final InternalInventory crystalInv = new AppEngInternalInventory(this, 1, 64, new AllowItemFilter(AGSingletons.EMBER_CRYSTAL_CHARGED));
    private final InternalInventory outputInv = new AppEngInternalInventory(this, 1, 64);
    private final InternalInventory combinedInputInv = new CombinedInternalInventory(this.inputInv, this.crystalInv);
    private final InternalInventory inv = new CombinedInternalInventory(this.combinedInputInv, this.outputInv);
    private final FilteredInternalInventory combinedInputExposed = new FilteredInternalInventory(this.combinedInputInv, AEItemFilters.INSERT_ONLY);
    private final FilteredInternalInventory outputExposed = new FilteredInternalInventory(this.outputInv, AEItemFilters.EXTRACT_ONLY);
    private final InternalInventory invExposed = new CombinedInternalInventory(this.combinedInputExposed, this.outputExposed);
    private final CustomTankInv tankInv = new CustomTankInv(this::onChangeTank, GenericStackInv.Mode.STORAGE, 2);
    private final IUpgradeInventory upgrades = UpgradeInventories.forMachine(AGSingletons.GENESIS_SYNTHESIZER, 4, this::saveChanges);
    private final ConfigManager configManager = new ConfigManager(this::onConfigChanged);
    private final GenericStackInv crystalTank = new GenericItemTank(null, AGSingletons.EMBER_CRYSTAL_CHARGED);
    private boolean isWorking = false;
    private int workingGraceTicks = 0;
    private boolean chargingCrystalTank = false;
    private boolean hasInventoryChanged = false;
    private GenesisSynthesizerRecipe cachedTask = null;
    private int progress = 0;
    private boolean showWarning = false;


    private final Set<Direction> outputSides = EnumSet.noneOf(Direction.class);

    public GenesisSynthesizerBlockEntity(BlockPos pos, BlockState blockState) {
        super(GlodUtil.getTileType(GenesisSynthesizerBlockEntity.class, GenesisSynthesizerBlockEntity::new, AGSingletons.GENESIS_SYNTHESIZER), pos, blockState);
        this.isWorking = blockState.hasProperty(GenesisSynthesizerBlock.WORKING) && blockState.getValue(GenesisSynthesizerBlock.WORKING);
        this.getMainNode().setIdlePowerUsage(0).addService(IGridTickable.class, this);
        this.setInternalMaxPower(POWER_MAXIMUM_AMOUNT);
        this.setPowerSides(getGridConnectableSides(getOrientation()));
        this.configManager.registerSetting(Settings.AUTO_EXPORT, YesNo.NO);
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return EnumSet.complementOf(EnumSet.of(orientation.getSide(RelativeSide.TOP)));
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

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        this.tankInv.writeToChildTag(data, "tank", registries);
        this.crystalTank.writeToChildTag(data, "crystal_tank", registries);
        this.upgrades.writeToNBT(data, "upgrades", registries);
        this.configManager.writeToNBT(data, registries);
        var sides = new ListTag();
        for (var side : this.outputSides) {
            sides.add(StringTag.valueOf(side.getName()));
        }
        data.put("output_side", sides);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        this.tankInv.readFromChildTag(data, "tank", registries);
        this.crystalTank.readFromChildTag(data, "crystal_tank", registries);
        this.upgrades.readFromNBT(data, "upgrades", registries);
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

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (int index = 0; index < this.tankInv.size(); index++) {
            var stack = this.tankInv.getStack(index);
            if (stack != null) {
                stack.what().addDrops(stack.amount(), drops, level, pos);
            }
        }
        var crystalStack = this.crystalTank.getStack(0);
        if (crystalStack != null) {
            crystalStack.what().addDrops(crystalStack.amount(), drops, level, pos);
        }
        for (var upgrade : upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.tankInv.clear();
        this.crystalTank.clear();
        this.upgrades.clear();
    }

    private void onChangeTank() {
        onChangeInventory();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        onChangeInventory();
    }

    private void onChangeInventory() {
        this.hasInventoryChanged = true;
        this.chargeCrystalTank();
        this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    private void onConfigChanged(IConfigManager manager, Setting<?> setting) {
        if (setting == Settings.AUTO_EXPORT) this.onOutputSideChanged();
    }

    private void onOutputSideChanged() {
        if (this.hasAutoExportWork()) {
            this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        }
        saveChanges();
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.inv;
    }

    public InternalInventory getInputInv() {
        return this.inputInv;
    }

    public InternalInventory getCrystalInv() {
        return this.crystalInv;
    }

    public InternalInventory getOutputExposed() {
        return this.outputExposed;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction facing) {
        return this.invExposed;
    }

    public GenericStackInv getTank() {
        return this.tankInv;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public Set<Direction> getOutputSides() {
        return this.outputSides;
    }

    public void setOutputSide(Direction side, boolean value) {
        if (value) this.outputSides.add(side);
        else this.outputSides.remove(side);
        this.onOutputSideChanged();
    }

    public int getProgress() {
        return this.progress;
    }

    public void addProgress(int delta) {
        this.progress += delta;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public boolean isWorking() {
        return this.isWorking;
    }

    public void setWorking(boolean work) {
        if (work != this.isWorking) {
            this.isWorking = work;
            this.updateBlockState(work);
        }
    }

    public InternalInventory getOutput() {
        return this.outputInv;
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.configManager;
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
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(TickRates.Inscriber, !this.hasAutoExportWork() && !this.hasCraftWork() && !this.isWorking);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (this.hasInventoryChanged) {
            if (this.level != null) {
                GenesisSynthesizerRecipe recipe = this.findRecipe(this.level);
                if (recipe != this.cachedTask) {
                    this.setProgress(0);
                    this.cachedTask = recipe;
                    if (recipe == null && this.workingGraceTicks <= 0) {
                        this.setWorking(false);
                    }
                }
            }
            this.hasInventoryChanged = false;
        }

        boolean online = this.getGridNode() != null && this.getGridNode().isOnline();
        if (!online) {
            this.workingGraceTicks = 0;
            this.setWorking(false);
            this.showWarning = false;
            if (this.sendStack()) return TickRateModulation.URGENT;
            return this.hasAutoExportWork() || this.hasCraftWork() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
        }

        if (this.hasCraftWork()) {
            this.workingGraceTicks = 0;
            this.setWorking(true);
            getMainNode().ifPresent(grid -> {
                IEnergyService eg = grid.getEnergyService();
                IEnergySource src = this;

                final int speedFactor =
                        switch (this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD)) {
                            case 1 -> 8; // 25 ticks
                            case 2 -> 16; // 13 ticks
                            case 3 -> 32; // 7 ticks
                            case 4 -> 64; // 4 ticks
                            default -> 4; // 50 ticks
                        };

                final int progressReq = MAX_PROGRESS - this.getProgress();
                final float powerRatio = progressReq < speedFactor ? (float) progressReq / speedFactor : 1;
                final int requiredTicks = Mth.ceil((float) MAX_PROGRESS / speedFactor);
                final long aeConsumption = Mth.lfloor(((double) Objects.requireNonNull(getTask()).getEnergy() / requiredTicks) * powerRatio);
                final double powerThreshold = aeConsumption - 0.01;

                double powerReq = this.extractAEPower(aeConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);

                if (powerReq <= powerThreshold) {
                    src = eg;
                    var oldPowerReq = powerReq;
                    powerReq = eg.extractAEPower(aeConsumption, Actionable.SIMULATE, PowerMultiplier.CONFIG);
                    if (oldPowerReq > powerReq) {
                        src = this;
                        powerReq = oldPowerReq;
                    }
                }

                if (powerReq > powerThreshold) {
                    src.extractAEPower(aeConsumption, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    this.addProgress(speedFactor);
                    this.showWarning = false;
                } else {
                    if (powerReq > 0) {
                        var progressRatio = src == this
                                ? powerReq / aeConsumption
                                : (powerReq - 10 * eg.getIdlePowerUsage()) / aeConsumption;
                        var factor = Mth.floor(progressRatio * speedFactor);

                        if (factor > 1) {
                            var extracted = src.extractAEPower(
                                    (double) (aeConsumption * factor) / speedFactor,
                                    Actionable.MODULATE,
                                    PowerMultiplier.CONFIG);
                            var actualFactor = Mth.floor(extracted / aeConsumption * speedFactor);
                            this.addProgress(actualFactor);
                        }
                    }

                    this.showWarning = true;
                }
            });

            if (this.getProgress() >= MAX_PROGRESS) {
                this.setProgress(0);
                final GenesisSynthesizerRecipe out = this.getTask();
                if (out != null) {
                    final ItemStack output = out.getResultItem();
                    final FluidStack fluidOut = out.getResultFluid();

                    if ((out.isItemOutput()
                            && this.outputInv
                            .insertItem(0, output, false)
                            .isEmpty())
                            || (!out.isItemOutput()
                            && this.tankInv.add(1, AEFluidKey.of(fluidOut), fluidOut.getAmount())
                            >= fluidOut.getAmount() - 0.01)) {
                        this.setProgress(0);

                        GenericStack fluid = this.tankInv.getStack(0);
                        FluidStack fluidStack = null;
                        if (fluid != null) {
                            AEKey aeKey = fluid.what();
                            if (aeKey instanceof AEFluidKey key) {
                                fluidStack = key.toStack((int) fluid.amount());
                            }
                        }

                        consume:
                        for (var input : out.getValidInputs()) {
                            for (int x = 0; x < this.combinedInputInv.size(); x++) {
                                var stack = this.combinedInputInv.getStackInSlot(x);
                                if (input.checkType(stack)) {
                                    input.consume(stack);
                                    this.combinedInputInv.setItemDirect(x, stack);
                                }

                                if (input.isEmpty()) {
                                    continue consume;
                                }
                            }
                            GenericStack crystalStack = this.crystalTank.getStack(0);
                            ItemStack crystalItemStack = crystalStack != null ? ((AEItemKey) crystalStack.what()).toStack((int) crystalStack.amount()) : ItemStack.EMPTY;
                            if (input.checkType(crystalItemStack)) {
                                input.consume(crystalItemStack);
                                this.crystalTank.setStack(0, GenericStack.fromItemStack(crystalItemStack));
                            }

                            if (fluidStack != null && !input.isEmpty() && input.checkType(fluidStack)) {
                                input.consume(fluidStack);
                            }
                        }

                        if (fluidStack != null) {
                            if (fluidStack.isEmpty()) {
                                this.tankInv.setStack(0, null);
                            } else {
                                this.tankInv.setStack(
                                        0,
                                        new GenericStack(
                                                Objects.requireNonNull(AEFluidKey.of(fluidStack)),
                                                fluidStack.getAmount()));
                            }
                        }

                        this.chargeCrystalTank();
                    }
                }
                this.saveChanges();
                this.sendStack();
                this.cachedTask = null;
                this.hasInventoryChanged = false;
                if (!this.hasCraftWork()) {
                    this.workingGraceTicks = WORKING_GRACE_TICKS;
                }
                return TickRateModulation.URGENT;
            }
        } else {
            this.showWarning = false;
            if (this.workingGraceTicks > 0) {
                this.workingGraceTicks--;
                if (this.workingGraceTicks == 0) {
                    this.setWorking(false);
                }
            } else {
                this.setWorking(false);
            }
        }

        if (this.sendStack()) return TickRateModulation.URGENT;

        return this.workingGraceTicks > 0 || this.hasCraftWork()
                ? TickRateModulation.URGENT
                : this.hasAutoExportWork() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
    }

    private boolean hasAutoExportWork() {
        return (!this.outputInv.getStackInSlot(0).isEmpty()
                || this.tankInv.getStack(1) != null
                || this.tankInv.getAmount(1) > 0)
                && configManager.getSetting(Settings.AUTO_EXPORT) == YesNo.YES
                && !this.outputSides.isEmpty();
    }

    private boolean hasCraftWork() {
        var task = this.getTask();
        if (task != null) {
            if (task.isItemOutput()) {
                return this.outputInv.insertItem(0, task.getResultItem(), true).isEmpty();
            } else {
                var fluid = task.getResultFluid();
                return this.tankInv.canAdd(1, AEFluidKey.of(fluid), fluid.getAmount());
            }
        }

        this.setProgress(0);
        return false;
    }

    @Override
    public boolean sendStack() {
        if (!this.hasAutoExportWork()) return false;
        return this.sendItem(this.outputInv, this.getOutputSides(), this.getBlockPos(), this.level)
                || this.sendFluid(this.tankInv, 1, this.getOutputSides(), this.getBlockPos(), this.level);
    }

    @Nullable
    public GenesisSynthesizerRecipe getTask() {
        if (this.cachedTask == null && level != null) {

            this.cachedTask = findRecipe(level);
        }
        return this.cachedTask;
    }

    private GenesisSynthesizerRecipe findRecipe(Level level) {
        List<ItemStack> inputs = new ArrayList<>();
        for (var x = 0; x < this.inputInv.size(); x++) {
            inputs.add(this.inputInv.getStackInSlot(x));
        }
        GenericStack crystalStack = this.crystalTank.getStack(0);
        ItemStack crystalItemStack = crystalStack != null ? ((AEItemKey) crystalStack.what()).toStack((int) crystalStack.amount()) : ItemStack.EMPTY;
        inputs.add(crystalItemStack);

        return GenesisSynthesizerRecipes.findRecipe(level, inputs, this.tankInv.getStack(0));
    }

    private void updateBlockState(boolean working) {
        if (this.level != null && !this.notLoaded() && !this.isRemoved()) {
            BlockState current = this.level.getBlockState(this.worldPosition);
            if (current.getBlock() instanceof GenesisSynthesizerBlock) {
                BlockState newState = current.setValue(GenesisSynthesizerBlock.WORKING, working);
                if (current != newState) {
                    this.level.setBlock(this.worldPosition, newState, 2);
                }
            }
        }
    }

    private void chargeCrystalTank() {
        if (this.chargingCrystalTank) return;
        ItemStack crystalInvStack = this.crystalInv.getStackInSlot(0);
        if (!crystalInvStack.isEmpty() && crystalInvStack.is(AGSingletons.EMBER_CRYSTAL_CHARGED)) {
            int current = this.getCrystalCount();
            int space = MAX_CRYSTAL_TANK - current;
            if (space > 0) {
                this.chargingCrystalTank = true;
                try {
                    ItemStack extracted = this.crystalInv.extractItem(0, space, false);
                    if (!extracted.isEmpty()) {
                        this.crystalTank.setStack(0, new GenericStack(
                                AEItemKey.of(AGSingletons.EMBER_CRYSTAL_CHARGED),
                                current + extracted.getCount()));
                    }
                } finally {
                    this.chargingCrystalTank = false;
                }
            }
        }
    }

    public int getCrystalCount() {
        return Math.toIntExact(this.crystalTank.getAmount(0));
    }

    public boolean showWarning() {
        return this.showWarning;
    }

    private record RestrictItemFilter(Item RESTRICTED_ITEM) implements IAEItemFilter {

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return !stack.is(this.RESTRICTED_ITEM);
        }
    }

    private record AllowItemFilter(Item ALLOWED_ITEM) implements IAEItemFilter {

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return stack.is(this.ALLOWED_ITEM);
        }
    }

    private static class GenericItemTank extends GenericStackInv {

        private final Item RESTRICTED_ITEM;

        public GenericItemTank(@Nullable Runnable listener, Item item) {
            super(Set.of(AEKeyType.items()), listener, Mode.STORAGE, 1);
            this.setCapacity(AEKeyType.items(), GenesisSynthesizerBlockEntity.MAX_CRYSTAL_TANK);
            this.RESTRICTED_ITEM = item;
        }

        @Override
        public long getMaxAmount(AEKey key) {
            return getCapacity(key.getType());
        }

        @Override
        public boolean isAllowedIn(int slot, AEKey what) {
            return what instanceof AEItemKey itemKey && itemKey.toStack().is(this.RESTRICTED_ITEM);
        }
    }

    private static class CustomTankInv extends GenericStackInv {
        public CustomTankInv(@Nullable Runnable listener, Mode mode, int size) {
            super(Set.of(AEKeyType.fluids()), listener, mode, size);
            this.setCapacity(AEKeyType.fluids(), 16000);
        }

        @Override
        public boolean isAllowedIn(int slot, AEKey what) {
            if (slot == 1) return false;

            return super.isAllowedIn(slot, what);
        }

        @Override
        public long extract(int slot, AEKey what, long amount, Actionable mode) {
            if (slot == 0) return 0L;

            return super.extract(slot, what, amount, mode);
        }

        public boolean canAdd(int slot, AEFluidKey key, int amount) {
            var stack = this.getStack(slot);
            if (stack == null) return amount <= this.getMaxAmount(key);
            if (!stack.what().equals(key)) return false;
            return stack.amount() + amount <= this.getMaxAmount(key);
        }

        public int add(int slot, AEFluidKey key, int amount) {
            if (!canAdd(slot, key, amount)) return 0;

            var stack = this.getStack(slot);
            var newAmount = amount;
            if (stack != null) newAmount += (int) stack.amount();
            this.setStack(slot, new GenericStack(key, newAmount));
            return amount;
        }
    }
}
