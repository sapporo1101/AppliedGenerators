package io.github.sapporo1101.appgen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.sapporo1101.appgen.AppliedGenerators;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(targets = "guideme.compiler.tags.RecipeCompiler$RecipeTypeMapping")
public abstract class RecipeTypeMappingMixin {

    @Unique
    private static final Set<ResourceKey<Recipe<?>>> appgen$DEPRIORITIZED_RECIPES = Set.of(
            ResourceKey.create(Registries.RECIPE, AppliedGenerators.id("crafting/crystal_resonance_generator_alt")),
            ResourceKey.create(Registries.RECIPE, AppliedGenerators.id("crafting/advanced_resonance_generator_alt"))
    );

    @WrapOperation(
            method = "createAll(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/world/item/Item;)Ljava/util/stream/Stream;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Recipe;isSpecial()Z")
    )
    private boolean appgen$deprioritizeAltRecipes(Recipe<?> instance, Operation<Boolean> original, @Local(name = "holder") RecipeHolder<?> holder) {
        return original.call(instance) || appgen$DEPRIORITIZED_RECIPES.contains(holder.id());
    }
}
