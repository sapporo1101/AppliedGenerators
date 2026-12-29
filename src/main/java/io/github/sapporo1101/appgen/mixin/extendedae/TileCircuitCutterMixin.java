package io.github.sapporo1101.appgen.mixin.extendedae;

import com.glodblock.github.extendedae.common.tileentities.TileCircuitCutter;
import com.glodblock.github.extendedae.recipe.CircuitCutterRecipe;
import com.glodblock.github.glodium.recipe.CommonRecipeContext;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.sapporo1101.appgen.xmod.extendedae.ExtendedAECompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TileCircuitCutter.class, remap = false)
public abstract class TileCircuitCutterMixin {

    @Shadow
    @Final
    private CommonRecipeContext<CircuitCutterRecipe> ctx;

    @ModifyReturnValue(method = "getMaxProcess", at = @At("RETURN"))
    private double appgen$scaleMaxProcess(double original) {
        if (this.ctx.currentRecipe != null && ExtendedAECompat.hasStackCard(this)) {
            return original * ExtendedAECompat.getMaxBatch(this.ctx.currentRecipe.value());
        }
        return original;
    }
}
