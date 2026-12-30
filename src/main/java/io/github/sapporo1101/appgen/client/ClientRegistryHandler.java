package io.github.sapporo1101.appgen.client;


import appeng.client.InitScreens;
import appeng.core.localization.Tooltips;
import io.github.sapporo1101.appgen.client.gui.*;
import io.github.sapporo1101.appgen.client.item.FluxFillLevelProperty;
import io.github.sapporo1101.appgen.client.render.PatternBufferRenderer;
import io.github.sapporo1101.appgen.client.render.SpatialCollapseGeneratorRenderer;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blocks.DegenerateCoreBlock;
import io.github.sapporo1101.appgen.common.items.SpatialCollapseCellItem;
import io.github.sapporo1101.appgen.menu.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientRegistryHandler {
    public static final ClientRegistryHandler INSTANCE = new ClientRegistryHandler();

    @SubscribeEvent
    public void registerGui(RegisterMenuScreensEvent event) {
        InitScreens.register(event, FluxCellMenu.TYPE, FluxCellScreen::new, "/screens/flux_cell.json");
        InitScreens.register(event, GenesisSynthesizerMenu.TYPE, GenesisSynthesizerScreen::new, "/screens/genesis_synthesizer.json");
        InitScreens.register(event, SingularityGeneratorMenu.TYPE, SingularityGeneratorScreen::new, "/screens/singularity_generator.json");
        InitScreens.register(event, FluxGeneratorMenu.TYPE, FluxGeneratorScreen::new, "/screens/flux_generator.json");
        InitScreens.register(event, PatternBufferMenu.TYPE, PatternBufferScreen::new, "/screens/pattern_buffer.json");
        InitScreens.register(event, SmelterMenu.TYPE, SmelterScreen::new, "/screens/smelter.json");
        InitScreens.register(event, SpatialCollapseGeneratorMenu.TYPE, SpatialCollapseGeneratorScreen::new, "/screens/spatial_collapse_generator.json");
    }

    @SubscribeEvent
    public void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AGSingletons.PATTERN_BUFFER.get().getBlockEntityType(), PatternBufferRenderer::new);
        event.registerBlockEntityRenderer(AGSingletons.SPATIAL_COLLAPSE_GENERATOR.get().getBlockEntityType(), SpatialCollapseGeneratorRenderer::new);
    }

    @SubscribeEvent
    public void registerItemModelProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(FluxFillLevelProperty.ID, FluxFillLevelProperty.CODEC);
    }

    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).hideTooltip()) {
            return;
        }

        List<Component> extra = new ArrayList<>();
        if (stack.getItem() instanceof SpatialCollapseCellItem cell) {
            cell.appendTooltipLines(stack, extra::add);
        } else if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof DegenerateCoreBlock core) {
            extra.add(Component.translatable(
                    "tooltip.appgen.degenerate_core.multiplier",
                    Component.literal(String.format(Locale.ROOT, "%.2f", core.getExponent()))
                            .withStyle(Style.EMPTY.withColor(core.getAccentColor()))
            ).withStyle(Tooltips.NORMAL_TOOLTIP_TEXT));
        }

        if (!extra.isEmpty()) {
            List<Component> tooltip = event.getToolTip();
            tooltip.addAll(Math.min(1, tooltip.size()), extra);
        }
    }
}
