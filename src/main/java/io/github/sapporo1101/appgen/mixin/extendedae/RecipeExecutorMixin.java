package io.github.sapporo1101.appgen.mixin.extendedae;

import appeng.api.inventories.InternalInventory;
import com.glodblock.github.extendedae.api.IRecipeMachine;
import com.glodblock.github.extendedae.util.RecipeExecutor;
import com.glodblock.github.glodium.recipe.RecipeSearchContext;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.sapporo1101.appgen.xmod.extendedae.ExtendedAECompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;

@Mixin(value = RecipeExecutor.class, remap = false)
public abstract class RecipeExecutorMixin<T extends Recipe<?>> {

    @Shadow
    @Final
    private IRecipeMachine<?, T> machine;

    @Shadow
    @Final
    private Function<T, ItemStack> outputGetter;

    @ModifyExpressionValue(
            method = "execute(IZ)Lappeng/api/networking/ticking/TickRateModulation;",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/glodblock/github/extendedae/util/RecipeExecutor;energyMultiplier:I",
                    opcode = Opcodes.GETFIELD
            )
    )
    private int appgen$scaleEnergyMultiplier(int original) {
        RecipeHolder<T> currentRecipe = this.machine.getContext().currentRecipe;
        if (currentRecipe != null && ExtendedAECompat.hasStackCard(this.machine)) {
            return original * ExtendedAECompat.getMaxBatch(currentRecipe.value());
        }
        return original;
    }

    @WrapOperation(
            method = "execute(IZ)Lappeng/api/networking/ticking/TickRateModulation;",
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

        InternalInventory output = this.machine.getOutput();
        int maxRuns = ExtendedAECompat.getMaxBatch(runRecipe.value());
        for (int i = 0; i < maxRuns; i++) {
            if (!original.call(ctx, runRecipe)) {
                break;
            }
            ItemStack out = this.outputGetter.apply(runRecipe.value()).copy();
            if (output.insertItem(0, out, true).isEmpty()) {
                ctx.runRecipe(runRecipe);
                output.insertItem(0, out, false);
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
