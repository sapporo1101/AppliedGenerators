package io.github.sapporo1101.appgen.client;

import appeng.core.localization.Tooltips;
import appeng.init.client.InitScreens;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.api.AGComponents;
import io.github.sapporo1101.appgen.client.gui.*;
import io.github.sapporo1101.appgen.client.render.PatternBufferRenderer;
import io.github.sapporo1101.appgen.client.render.SpatialCollapseGeneratorRenderer;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.PatternBufferBlockEntity;
import io.github.sapporo1101.appgen.common.blockentities.SpatialCollapseGeneratorBlockEntity;
import io.github.sapporo1101.appgen.common.blocks.DegenerateCoreBlock;
import io.github.sapporo1101.appgen.common.blocks.networking.FluxCellBlockItem;
import io.github.sapporo1101.appgen.common.items.SpatialCollapseCellItem;
import io.github.sapporo1101.appgen.menu.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
    public void registerModels(ModelEvent.RegisterGeometryLoaders event) {
        BlockEntityRenderers.register(GlodUtil.getTileType(PatternBufferBlockEntity.class), context -> new PatternBufferRenderer());
        BlockEntityRenderers.register(GlodUtil.getTileType(SpatialCollapseGeneratorBlockEntity.class), SpatialCollapseGeneratorRenderer::new);
    }

    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation filledProp = AppliedGenerators.id("filled");
            ItemProperties.register(AGSingletons.SPATIAL_COLLAPSE_CELL_1, filledProp,
                    (stack, level, entity, seed) -> stack.has(AGComponents.SPATIAL_COLLAPSE_DATA) ? 1.0F : 0.0F);
            ItemProperties.register(AGSingletons.SPATIAL_COLLAPSE_CELL_2, filledProp,
                    (stack, level, entity, seed) -> stack.has(AGComponents.SPATIAL_COLLAPSE_DATA) ? 1.0F : 0.0F);
            ItemProperties.register(AGSingletons.SPATIAL_COLLAPSE_CELL_4, filledProp,
                    (stack, level, entity, seed) -> stack.has(AGComponents.SPATIAL_COLLAPSE_DATA) ? 1.0F : 0.0F);
            ResourceLocation fluxFillProp = AppliedGenerators.id("flux_fill_level");
            ItemProperties.register(AGSingletons.FLUX_CELL.asItem(), fluxFillProp,
                    (stack, level, entity, seed) -> stack.getItem() instanceof FluxCellBlockItem cell ? (float) cell.getFillLevel(stack) : 0.0F);
            ItemProperties.register(AGSingletons.DENSE_FLUX_CELL.asItem(), fluxFillProp,
                    (stack, level, entity, seed) -> stack.getItem() instanceof FluxCellBlockItem cell ? (float) cell.getFillLevel(stack) : 0.0F);
        });
    }

    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.has(DataComponents.HIDE_TOOLTIP)) {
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
