package io.github.sapporo1101.appgen.mixin.extendedae;

import com.glodblock.github.extendedae.api.IRecipeMachine;
import com.glodblock.github.extendedae.util.RecipeExecutor;
import com.glodblock.github.glodium.recipe.RecipeSearchContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.sapporo1101.appgen.xmod.extendedae.ExtendedAECompat;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RecipeExecutor.class, remap = false)
public abstract class RecipeExecutorMixin<T extends Recipe<?>> {

    @Shadow
    @Final
    private IRecipeMachine<?, T> machine;

    @WrapOperation(
            method = "execute(I)Lappeng/api/networking/ticking/TickRateModulation;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/glodblock/github/glodium/recipe/RecipeSearchContext;testRecipe(Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"
            )
    )
    private boolean appgen$batchExecute(
            RecipeSearchContext<?, T> ctx,
            RecipeHolder<T> runRecipe,
            Operation<Boolean> original
    ) {
        if (!ExtendedAECompat.hasStackCard(this.machine)) {
            return original.call(ctx, runRecipe);
        }

        int maxRuns = ExtendedAECompat.getMaxBatch(runRecipe.value());
        for (int i = 0; i < maxRuns; i++) {
            if (!original.call(ctx, runRecipe)) {
                break;
            }
            if (this.machine.collectOutputs(runRecipe.value())) {
                ctx.runRecipe(runRecipe);
            } else {
                if (i == 0) {
                    ctx.stuck = true;
                }
                break;
            }
        }
        return false;
    }
}
