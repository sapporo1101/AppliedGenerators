package io.github.sapporo1101.appgen.client.gui;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ITooltip;
import appeng.client.gui.widgets.ProgressBar;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.core.definitions.AEItems;
import appeng.util.ReadableNumberConverter;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.client.button.AGIcon;
import io.github.sapporo1101.appgen.client.button.AGServerSettingToggleButton;
import io.github.sapporo1101.appgen.client.button.ActionEPPButton;
import io.github.sapporo1101.appgen.client.gui.subgui.OutputSideConfig;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.menu.SpatialCollapseGeneratorMenu;
import io.github.sapporo1101.appgen.network.AGNetworkHandler;
import io.github.sapporo1101.appgen.network.packet.CAGGenericPacket;
import io.github.sapporo1101.appgen.util.CommaSeparator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SpatialCollapseGeneratorScreen extends UpgradeableScreen<SpatialCollapseGeneratorMenu> {
    private static final int ARROW_X = 68;
    private static final int ARROW_Y = 34;

    private final ProgressBar pb;
    private final Blitter burnArrow;
    private final Blitter releaseArrow;
    private final ArrowTooltipWidget releaseTooltip;
    private final ServerSettingToggleButton<RedstoneMode> redstoneMode;
    private final AGServerSettingToggleButton<YesNo> meExportBtn;
    private final ActionEPPButton outputSideBtn;

    public SpatialCollapseGeneratorScreen(SpatialCollapseGeneratorMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.pb = new ProgressBar(this.menu, style.getImage("progressBar"), ProgressBar.Direction.VERTICAL);
        this.widgets.add("progressBar", this.pb);
        this.burnArrow = style.getImage("burnArrow");
        this.releaseArrow = style.getImage("releaseArrow");
        this.releaseTooltip = new ArrowTooltipWidget(this.burnArrow.getSrcWidth(), this.burnArrow.getSrcHeight());
        this.widgets.add("releaseTooltip", this.releaseTooltip);
        this.meExportBtn = new AGServerSettingToggleButton<>(AGSettings.ME_EXPORT, YesNo.NO);
        this.addToLeftToolbar(this.meExportBtn);
        this.outputSideBtn = new ActionEPPButton(_ -> this.openOutputConfig(), AGIcon.OUTPUT_SIDES.getBlitter());
        this.outputSideBtn.setMessage(Component.translatable("gui.appgen.set_output_sides.open"));
        this.addToLeftToolbar(this.outputSideBtn);
        this.redstoneMode = new ServerSettingToggleButton<>(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.addToLeftToolbar(this.redstoneMode);
    }

    private void openOutputConfig() {
        if (this.getMenu().getHost() != null) {
            switchToScreen(new OutputSideConfig<>(
                    this,
                    new ItemStack(AGSingletons.SPATIAL_COLLAPSE_GENERATOR),
                    this.getMenu().getHost(),
                    this.getMenu().getOutputSides(),
                    (side, value) -> AGNetworkHandler.INSTANCE.sendToServer(new CAGGenericPacket("set_side", side, value))
            ));
        }
    }

    @Override
    public void extractSlot(GuiGraphicsExtractor guiGraphics, Slot s, int mouseX, int mouseY) {
        boolean locked = s == this.menu.cellSlot && this.menu.isCellSlotLocked();
        if (locked) {
            LockedSlotRenderer.drawBackground(guiGraphics, s);
        }
        super.extractSlot(guiGraphics, s, mouseX, mouseY);
        if (locked) {
            LockedSlotRenderer.drawForeground(guiGraphics, s);
        }
    }

    @Override
    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        int burnWidth = this.menu.getBurnStep(this.burnArrow.getSrcWidth());
        int releaseWidth = this.menu.getReleaseStep(this.releaseArrow.getSrcWidth());
        if (releaseWidth > burnWidth) {
            this.releaseArrow.copy()
                    .src(this.releaseArrow.getSrcX() + burnWidth, this.releaseArrow.getSrcY(), releaseWidth - burnWidth, this.releaseArrow.getSrcHeight())
                    .dest(ARROW_X + burnWidth, ARROW_Y)
                    .blit(guiGraphics);
        }
        if (burnWidth > 0) {
            this.burnArrow.copy()
                    .srcWidth(burnWidth)
                    .dest(ARROW_X, ARROW_Y)
                    .blit(guiGraphics);
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.pb.setFullMsg(Component.translatable(
                "gui.appgen.spatial_collapse_generator.progress",
                CommaSeparator.FORMATTER.format(this.menu.storedFE),
                CommaSeparator.FORMATTER.format(this.menu.maxGeneratableFE),
                CommaSeparator.FORMATTER.format(Math.round(this.menu.lastGeneratePerTick)),
                CommaSeparator.FORMATTER.format(this.menu.generatableFE)
        ));
        if (this.menu.processing) {
            int releaseSeconds = this.menu.getReleaseRemainingSeconds();
            this.releaseTooltip.setTooltipMessage(releaseSeconds > 0
                    ? Component.translatable("gui.appgen.spatial_collapse_generator.cell_release", releaseSeconds)
                    : Component.translatable("gui.appgen.spatial_collapse_generator.cell_release_ready"));
        } else if (this.menu.generatableFE > 0) {
            this.releaseTooltip.setTooltipMessage(Component.translatable("gui.appgen.spatial_collapse_generator.cell_released"));
        } else {
            this.releaseTooltip.setTooltipMessage(null);
        }
        int remainingSeconds = this.menu.getRemainingSeconds();
        this.setTextHidden("remaining_time", remainingSeconds <= 0);
        this.setTextHidden("generation_rate", remainingSeconds <= 0);
        this.setTextContent("remaining_time", Component.translatable(
                "gui.appgen.spatial_collapse_generator.remaining_time",
                remainingSeconds
        ));
        this.setTextContent("generation_rate", Component.translatable(
                "gui.appgen.spatial_collapse_generator.generation_rate",
                ReadableNumberConverter.format(Math.round(this.menu.lastGeneratePerTick), 4)
        ));
        this.redstoneMode.set(this.getMenu().getRedStoneMode());
        this.redstoneMode.setVisibility(this.getMenu().hasUpgrade(AEItems.REDSTONE_CARD));
        this.meExportBtn.set(this.getMenu().getMeExport());
        this.outputSideBtn.setVisibility(this.meExportBtn.getCurrentValue() == YesNo.NO);
    }

    private static class ArrowTooltipWidget extends AbstractWidget implements ITooltip {
        private Component tooltip;

        ArrowTooltipWidget(int width, int height) {
            super(0, 0, width, height, Component.empty());
            this.active = false;
        }

        void setTooltipMessage(Component tooltip) {
            this.tooltip = tooltip;
        }

        @Override
        protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        }

        @Override
        protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        }

        @Override
        public List<Component> getTooltipMessage() {
            return this.tooltip != null ? List.of(this.tooltip) : List.of();
        }

        @Override
        public Rect2i getTooltipArea() {
            return new Rect2i(this.getX(), this.getY(), this.width, this.height);
        }

        @Override
        public boolean isTooltipAreaVisible() {
            return this.tooltip != null;
        }
    }
}