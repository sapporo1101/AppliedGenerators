package io.github.sapporo1101.appgen.mixin.extendedae;

import com.glodblock.github.extendedae.common.tileentities.TileCrystalAssembler;
import com.glodblock.github.extendedae.recipe.CrystalAssemblerRecipe;
import com.glodblock.github.glodium.recipe.CommonRecipeContext;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.sapporo1101.appgen.xmod.extendedae.ExtendedAECompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TileCrystalAssembler.class, remap = false)
public abstract class TileCrystalAssemblerMixin {

    @Shadow
    @Final
    private CommonRecipeContext<CrystalAssemblerRecipe> ctx;

    @ModifyReturnValue(method = "getMaxProcess", at = @At("RETURN"))
    private double appgen$scaleMaxProcess(double original) {
        if (this.ctx.currentRecipe != null && ExtendedAECompat.hasStackCard(this)) {
            return original * ExtendedAECompat.getMaxBatch(this.ctx.currentRecipe.value());
        }
        return original;
    }
}
