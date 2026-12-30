package io.github.sapporo1101.appgen.menu;

import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.util.IConfigManager;
import appeng.client.gui.Icon;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;
import com.glodblock.github.glodium.network.packet.sync.ActionMap;
import com.glodblock.github.glodium.network.packet.sync.IActionHolder;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.common.blockentities.SpatialCollapseGeneratorBlockEntity;
import io.github.sapporo1101.appgen.menu.helper.DirectionSet;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SpatialCollapseGeneratorMenu extends UpgradeableMenu<SpatialCollapseGeneratorBlockEntity> implements IProgressProvider, IActionHolder {

    @GuiSync(3)
    public long generatableFE = 0;

    @GuiSync(4)
    public double lastGeneratePerTick = 0;

    @GuiSync(7)
    public long maxGeneratableFE = 0;

    @GuiSync(8)
    public YesNo meExport = YesNo.YES;

    @GuiSync(9)
    public DirectionSet outputSides = new DirectionSet(new ArrayList<>());

    @GuiSync(10)
    public boolean processing = false;

    @GuiSync(11)
    public long storedFE = 0;

    @GuiSync(12)
    public long earlyReleaseThreshold = 0;

    @GuiSync(13)
    public long baseFePerTick = 0;

    private final ActionMap actions = ActionMap.create();

    public final AppEngSlot cellSlot;

    public static final MenuType<SpatialCollapseGeneratorMenu> TYPE = MenuTypeBuilder
            .create(SpatialCollapseGeneratorMenu::new, SpatialCollapseGeneratorBlockEntity.class)
            .buildUnregistered(AppliedGenerators.id("spatial_collapse_generator"));

    public SpatialCollapseGeneratorMenu(int id, Inventory playerInventory, SpatialCollapseGeneratorBlockEntity host) {
        super(TYPE, id, playerInventory, host);
        this.cellSlot = new AppEngSlot(host.getInternalInventory(), 0) {
            @Override
            public boolean mayPickup(Player player) {
                return !SpatialCollapseGeneratorMenu.this.isCellSlotLocked() && super.mayPickup(player);
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !SpatialCollapseGeneratorMenu.this.isCellSlotLocked() && super.mayPlace(stack);
            }

            @Override
            public boolean isHighlightable() {
                return !SpatialCollapseGeneratorMenu.this.isCellSlotLocked() && super.isHighlightable();
            }
        };
        this.cellSlot.setIcon(Icon.BACKGROUND_SPATIAL_CELL);
        this.addSlot(this.cellSlot, SlotSemantics.MACHINE_INPUT);
        this.addSlot(new OutputSlot(host.getInternalInventory(), 1, Icon.BACKGROUND_SPATIAL_CELL_NO_SHADOW), SlotSemantics.MACHINE_OUTPUT);
        this.actions.put("set_side", o -> this.setOutputSide(o.get(0), o.get(1)));
    }

    public boolean isCellSlotLocked() {
        return this.isClientSide() ? this.processing : this.getHost().isProcessing();
    }

    private void setOutputSide(String name, boolean value) {
        var side = Direction.byName(name);
        if (side == null) return;
        if (value) {
            this.getHost().getOutputSides().add(side);
        } else {
            this.getHost().getOutputSides().remove(side);
        }
        this.getHost().saveChanges();
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        this.meExport = this.getHost().getConfigManager().getSetting(AGSettings.ME_EXPORT);
        this.setRedStoneMode(this.getHost().getConfigManager().getSetting(Settings.REDSTONE_CONTROLLED));
        this.outputSides.clear();
        this.outputSides.addAll(this.getHost().getOutputSides());
    }

    @Override
    public void broadcastChanges() {
        if (this.isServerSide()) {
            this.generatableFE = this.getHost().getGeneratableFE();
            this.maxGeneratableFE = this.getHost().getMaxGeneratableFE();
            this.lastGeneratePerTick = this.getHost().getLastGeneratePerTick();
            this.processing = this.getHost().isProcessing();
            this.storedFE = this.getHost().getStoredFE();
            this.earlyReleaseThreshold = this.getHost().getEarlyReleaseThreshold();
            this.baseFePerTick = this.getHost().getGeneratePerTick();
        }
        super.broadcastChanges();
    }

    @Override
    public int getCurrentProgress() {
        if (this.maxGeneratableFE <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) this.storedFE / this.maxGeneratableFE * this.getMaxProgress());
    }

    @Override
    public int getMaxProgress() {
        return 10;
    }

    public int getBurnStep(int steps) {
        if (this.generatableFE <= 0 || this.maxGeneratableFE <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) (this.maxGeneratableFE - this.generatableFE) / this.maxGeneratableFE * steps);
    }

    public int getRemainingSeconds() {
        if (this.generatableFE <= 0 || this.baseFePerTick <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) this.generatableFE / this.baseFePerTick / 20);
    }

    public int getReleaseRemainingSeconds() {
        if (!this.processing || this.baseFePerTick <= 0) {
            return 0;
        }
        long remainingForRelease = Math.max(0L, this.generatableFE - this.earlyReleaseThreshold);
        return (int) Math.ceil((double) remainingForRelease / this.baseFePerTick / 20);
    }

    public int getReleaseStep(int steps) {
        if (!this.processing || this.maxGeneratableFE <= 0) {
            return 0;
        }
        long releaseSpan = this.maxGeneratableFE - this.earlyReleaseThreshold;
        long burned = this.maxGeneratableFE - this.generatableFE;
        if (releaseSpan <= 0 || burned >= releaseSpan) {
            return steps;
        }
        return (int) Math.min(steps, Math.ceil((double) burned / releaseSpan * steps));
    }

    public YesNo getMeExport() {
        return this.meExport;
    }

    public List<Direction> getOutputSides() {
        return this.outputSides.sides();
    }

    @Override
    public @NotNull ActionMap getActionMap() {
        return this.actions;
    }
}
