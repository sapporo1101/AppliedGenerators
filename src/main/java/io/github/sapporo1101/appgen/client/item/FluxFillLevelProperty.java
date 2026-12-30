package io.github.sapporo1101.appgen.client.item;

import com.mojang.serialization.MapCodec;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.common.blocks.networking.FluxCellBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FluxFillLevelProperty implements RangeSelectItemModelProperty {
    public static final Identifier ID = AppliedGenerators.id("flux_fill_level");
    public static final MapCodec<FluxFillLevelProperty> CODEC = MapCodec.unit(FluxFillLevelProperty::new);

    @Override
    public float get(@NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return stack.getItem() instanceof FluxCellBlockItem cell ? (float) cell.getFillLevel(stack) : 0;
    }

    @Override
    public @NotNull MapCodec<? extends RangeSelectItemModelProperty> type() {
        return CODEC;
    }
}
