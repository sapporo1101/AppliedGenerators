package io.github.sapporo1101.appgen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.sapporo1101.appgen.AppliedGenerators;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(targets = "guideme.compiler.tags.RecipeCompiler$RecipeTypeMapping")
public abstract class RecipeTypeMappingMixin {

    @Unique
    private static final Set<ResourceLocation> appgen$DEPRIORITIZED_RECIPES = Set.of(
            AppliedGenerators.id("crafting/crystal_resonance_generator_alt"),
            AppliedGenerators.id("crafting/advanced_resonance_generator_alt")
    );

    @WrapOperation(
            method = "tryCreate(Lnet/minecraft/world/item/crafting/RecipeManager;Lnet/minecraft/world/item/Item;)Lguideme/document/block/LytBlock;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Recipe;isSpecial()Z")
    )
    private boolean appgen$deprioritizeAltRecipes(Recipe<?> instance, Operation<Boolean> original, @Local(name = "recipe") RecipeHolder<?> recipe) {
        return original.call(instance) || appgen$DEPRIORITIZED_RECIPES.contains(recipe.id());
    }
}
