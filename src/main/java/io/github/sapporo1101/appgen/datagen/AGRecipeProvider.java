package io.github.sapporo1101.appgen.datagen;

import appeng.api.ids.AETags;
import appeng.api.util.AEColor;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.datagen.providers.tags.ConventionTags;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.handlers.ChargerRecipeBuilder;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipeBuilder;
import com.glodblock.github.appflux.common.AFSingletons;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.glodblock.github.extendedae.recipe.CircuitCutterRecipeBuilder;
import com.glodblock.github.extendedae.recipe.CrystalAssemblerRecipeBuilder;
import com.glodblock.github.extendedae.recipe.CrystalFixerRecipeBuilder;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.recipe.GenesisSynthesizerRecipeBuilder;
import io.github.sapporo1101.appgen.util.AGTags;
import io.github.sapporo1101.appgen.xmod.ModConstants;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.pedroksl.advanced_ae.recipes.ReactionChamberRecipeBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AGRecipeProvider extends RecipeProvider {

    private static final String HAS_ITEM = "has_item";

    public AGRecipeProvider(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(out, lookup);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {

        // Crafting Table Recipes
        // Pattern Buffer
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.PATTERN_BUFFER)
                .pattern("IGI")
                .pattern("APF")
                .pattern("IGI")
                .define('I', Items.IRON_INGOT)
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('A', AEItems.ANNIHILATION_CORE)
                .define('P', AEItems.BLANK_PATTERN)
                .define('F', AEItems.FORMATION_CORE)
                .unlockedBy(HAS_ITEM, has(AEItems.BLANK_PATTERN))
                .save(recipeOutput, AppliedGenerators.id("crafting/pattern_buffer"));
        // Ember Block
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.EMBER_BLOCK)
                .pattern("EE")
                .pattern("EE")
                .define('E', AGSingletons.EMBER_CRYSTAL)
                .unlockedBy(HAS_ITEM, has(AGSingletons.EMBER_CRYSTAL))
                .save(recipeOutput, AppliedGenerators.id("crafting/ember_block"));
        // Ember Crystal
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.EMBER_CRYSTAL, 4)
                .requires(AGTags.EMBER_BLOCK)
                .unlockedBy(HAS_ITEM, has(AGTags.EMBER_BLOCK))
                .save(recipeOutput, AppliedGenerators.id("crafting/ember_crystal"));
        // Ignix Block
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.IGNIX_BLOCK)
                .pattern("II")
                .pattern("II")
                .define('I', AGSingletons.IGNIX_CRYSTAL)
                .unlockedBy(HAS_ITEM, has(AGSingletons.IGNIX_CRYSTAL))
                .save(recipeOutput, AppliedGenerators.id("crafting/ignix_block"));
        // Ignix Crystal
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.IGNIX_CRYSTAL, 4)
                .requires(AGTags.IGNIX_BLOCK)
                .unlockedBy(HAS_ITEM, has(AGTags.IGNIX_BLOCK))
                .save(recipeOutput, AppliedGenerators.id("crafting/ignix_crystal"));
        // Advanced Resonance Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.ADVANCED_RESONANCE_GENERATOR)
                .pattern("ABA")
                .pattern("AEA")
                .pattern("III")
                .define('A', Items.AMETHYST_SHARD)
                .define('B', AGTags.IGNIX_BLOCK)
                .define('E', AGSingletons.EMBER_CRYSTAL_CHARGED)
                .define('I', Items.IRON_INGOT)
                .unlockedBy(HAS_ITEM, has(AGTags.IGNIX_BLOCK))
                .save(recipeOutput, AppliedGenerators.id("crafting/advanced_resonance_generator"));
        // Crystal Resonance Generator (Part <-> Block)
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.CRYSTAL_RESONANCE_GENERATOR_PART)
                .requires(AEBlocks.CRYSTAL_RESONANCE_GENERATOR)
                .unlockedBy(HAS_ITEM, has(AEBlocks.CRYSTAL_RESONANCE_GENERATOR))
                .save(recipeOutput, AppliedGenerators.id("crafting/crystal_resonance_generator_part"));
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AEBlocks.CRYSTAL_RESONANCE_GENERATOR)
                .requires(AGSingletons.CRYSTAL_RESONANCE_GENERATOR_PART)
                .unlockedBy(HAS_ITEM, has(AGSingletons.CRYSTAL_RESONANCE_GENERATOR_PART))
                .save(recipeOutput, AppliedGenerators.id("crafting/crystal_resonance_generator_alt"));
        // Advanced Resonance Generator (Part <-> Block)
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.ADVANCED_RESONANCE_GENERATOR_PART)
                .requires(AGSingletons.ADVANCED_RESONANCE_GENERATOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.ADVANCED_RESONANCE_GENERATOR))
                .save(recipeOutput, AppliedGenerators.id("crafting/advanced_resonance_generator_part"));
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.ADVANCED_RESONANCE_GENERATOR)
                .requires(AGSingletons.ADVANCED_RESONANCE_GENERATOR_PART)
                .unlockedBy(HAS_ITEM, has(AGSingletons.ADVANCED_RESONANCE_GENERATOR_PART))
                .save(recipeOutput, AppliedGenerators.id("crafting/advanced_resonance_generator_alt"));
        // Flux Cell
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_CELL)
                .pattern("RDR")
                .pattern("DCD")
                .pattern("RDR")
                .define('R', AFSingletons.HARDEN_INSULATING_RESIN)
                .define('D', AEItems.SKY_DUST)
                .define('C', AFSingletons.CORE_1k)
                .unlockedBy(HAS_ITEM, has(AEItems.CALCULATION_PROCESSOR))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_cell"));
        // Dense Flux Cell
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.DENSE_FLUX_CELL)
                .pattern("CCC")
                .pattern("COC")
                .pattern("CCC")
                .define('C', AGSingletons.FLUX_CELL)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.FLUX_CELL))
                .save(recipeOutput, AppliedGenerators.id("crafting/dense_flux_cell"));
        // 1k Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_1K)
                .pattern("DED")
                .pattern("ELE")
                .pattern("DED")
                .define('D', ConventionTags.FLUIX_DUST)
                .define('E', AGSingletons.EMBER_CRYSTAL)
                .define('L', AEItems.LOGIC_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AEItems.LOGIC_PROCESSOR))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_1k"));
        // 4k Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_4K)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.IGNIX_DUST)
                .define('C', AGSingletons.COMPONENT_1K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1K))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_4k"));
        // 16k Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_16K)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.COPPER_DUST)
                .define('C', AGSingletons.COMPONENT_4K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4K))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_16k"));
        // 64k Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_64K)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.COPPER_DUST)
                .define('C', AGSingletons.COMPONENT_16K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16K))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_64k"));
        // 256k Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_256K)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.GOLD_DUST)
                .define('C', AGSingletons.COMPONENT_64K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64K))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_256k"));
        // 1M Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_1M)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.GOLD_DUST)
                .define('C', AGSingletons.COMPONENT_256K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_256K))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_1m"));
        // 4M Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_4M)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.DIAMOND_DUST)
                .define('C', AGSingletons.COMPONENT_1M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1M))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_4m"));
        // 16M Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_16M)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.DIAMOND_DUST)
                .define('C', AGSingletons.COMPONENT_4M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4M))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_16m"));
        // 64M Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_64M)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.NETHERITE_DUST)
                .define('C', AGSingletons.COMPONENT_16M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16M))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_64m"));
        // 256M Generating Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.COMPONENT_256M)
                .pattern("DOD")
                .pattern("CQC")
                .pattern("DCD")
                .define('D', AGTags.NETHERITE_DUST)
                .define('C', AGSingletons.COMPONENT_64M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64M))
                .save(recipeOutput, AppliedGenerators.id("crafting/component_256m"));
        // 1k Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_1K)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AEBlocks.FLUIX_BLOCK)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_1K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1K))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_1k"));
        // 4k Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_4K)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_1K)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_4K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4K))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_4k"));
        // 16k Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_16K)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_4K)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_16K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16K))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_16k"));
        // 64k Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_64K)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_16K)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_64K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64K))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_64k"));
        // 256k Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_256K)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_64K)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_256K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_256K))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_256k"));
        // 1M Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_1M)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_256K)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_1M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1M))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_1m"));
        // 4M Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_4M)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_1M)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_4M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4M))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_4m"));
        // 16M Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_16M)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_4M)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_16M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16M))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_16m"));
        // 64M Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_64M)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_16M)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_64M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64M))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_64m"));
        // 256M Singularity Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SINGULARITY_GENERATOR_256M)
                .pattern("IQI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.SINGULARITY_GENERATOR_64M)
                .define('Q', AEBlocks.QUANTUM_RING)
                .define('C', AGSingletons.COMPONENT_256M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_256M))
                .save(recipeOutput, AppliedGenerators.id("crafting/singularity_generator_256m"));
        // 1k Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_1K)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AEBlocks.FLUIX_BLOCK)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_1K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1K))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_1k"));
        // 4k Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_4K)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_1K)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_4K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4K))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_4k"));
        // 16k Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_16K)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_4K)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_16K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16K))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_16k"));
        // 64k Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_64K)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_16K)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_64K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64K))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_64k"));
        // 256k Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_256K)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_64K)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_256K)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_256K))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_256k"));
        // 1M Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_1M)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_256K)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_1M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_1M))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_1m"));
        // 4M Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_4M)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_1M)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_4M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_4M))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_4m"));
        // 16M Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_16M)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_4M)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_16M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_16M))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_16m"));
        // 64M Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_64M)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_16M)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_64M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_64M))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_64m"));
        // 256M Flux Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.FLUX_GENERATOR_256M)
                .pattern("IFI")
                .pattern("GCG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('G', AGSingletons.FLUX_GENERATOR_64M)
                .define('F', AGSingletons.FLUX_CELL)
                .define('C', AGSingletons.COMPONENT_256M)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.COMPONENT_256M))
                .save(recipeOutput, AppliedGenerators.id("crafting/flux_generator_256m"));
        // Genesis Synthesizer
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.GENESIS_SYNTHESIZER)
                .pattern("IEI")
                .pattern("OMO")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('E', AGSingletons.EMBER_CRYSTAL_CHARGED)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .define('M', AEBlocks.NOT_SO_MYSTERIOUS_CUBE)
                .define('T', AEBlocks.SKY_STONE_TANK)
                .unlockedBy(HAS_ITEM, has(AEBlocks.NOT_SO_MYSTERIOUS_CUBE))
                .save(recipeOutput, AppliedGenerators.id("crafting/genesis_synthesizer"));
        // Smelter
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SMELTER)
                .pattern("IEI")
                .pattern("PFP")
                .pattern("IEI")
                .define('I', Items.IRON_INGOT)
                .define('P', AEItems.CALCULATION_PROCESSOR)
                .define('E', AGSingletons.EMBER_CRYSTAL_CHARGED)
                .define('F', Blocks.FURNACE)
                .unlockedBy(HAS_ITEM, has(Blocks.FURNACE))
                .save(recipeOutput, AppliedGenerators.id("crafting/smelter"));
        // Spatial Collapse Generator
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_GENERATOR)
                .pattern("IEI")
                .pattern("GPG")
                .pattern("IOI")
                .define('I', Items.IRON_INGOT)
                .define('E', AGSingletons.ELECTRON_DEGENERATE_CORE)
                .define('G', AGSingletons.COMPONENT_64K)
                .define('P', AEBlocks.SPATIAL_IO_PORT)
                .define('O', AGSingletons.ORIGINATION_PROCESSOR)
                .unlockedBy(HAS_ITEM, has(AGSingletons.ELECTRON_DEGENERATE_CORE))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_generator"));
        // Spatial Collapse Cell Housing
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_HOUSING)
                .pattern("GSG")
                .pattern("S S")
                .pattern("NNN")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('S', AEItems.SINGULARITY)
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy(HAS_ITEM, has(AEItems.SINGULARITY))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_housing"));
        // 1³ Spatial Collapse Cell
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_1)
                .pattern("GSG")
                .pattern("SCS")
                .pattern("NNN")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('S', AEItems.SINGULARITY)
                .define('C', AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1)
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_1"));
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_1)
                .requires(AGSingletons.SPATIAL_COLLAPSE_CELL_HOUSING)
                .requires(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_1_storage"));
        // 2³ Spatial Collapse Cell
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_2)
                .pattern("GSG")
                .pattern("SCS")
                .pattern("NNN")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('S', AEItems.SINGULARITY)
                .define('C', AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2)
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_2"));
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_2)
                .requires(AGSingletons.SPATIAL_COLLAPSE_CELL_HOUSING)
                .requires(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_2_storage"));
        // 4³ Spatial Collapse Cell
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_4)
                .pattern("GSG")
                .pattern("SCS")
                .pattern("NNN")
                .define('G', AEBlocks.QUARTZ_GLASS)
                .define('S', AEItems.SINGULARITY)
                .define('C', AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4)
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_4"));
        ShapelessRecipeBuilder
                .shapeless(RecipeCategory.MISC, AGSingletons.SPATIAL_COLLAPSE_CELL_4)
                .requires(AGSingletons.SPATIAL_COLLAPSE_CELL_HOUSING)
                .requires(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4)
                .unlockedBy(HAS_ITEM, has(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4))
                .save(recipeOutput, AppliedGenerators.id("crafting/spatial_collapse_cell_4_storage"));

        // Smelting Recipes
        // Copper Ingot
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(AGSingletons.COPPER_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.COPPER_INGOT),
                        0.35F, 200
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.COPPER_DUST))
                .save(recipeOutput, AppliedGenerators.id("smelting/copper_ingot"));
        // Gold Ingot
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(AGSingletons.GOLD_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.GOLD_INGOT),
                        0.5F, 200
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.GOLD_DUST))
                .save(recipeOutput, AppliedGenerators.id("smelting/gold_ingot"));
        // Netherite Ingot
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(AGSingletons.NETHERITE_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.NETHERITE_INGOT),
                        1F, 200
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.NETHERITE_DUST))
                .save(recipeOutput, AppliedGenerators.id("smelting/netherite_ingot"));

        // Blasting Recipes
        // Copper Ingot
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(AGSingletons.COPPER_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.COPPER_INGOT),
                        0.35F, 100
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.COPPER_DUST))
                .save(recipeOutput, AppliedGenerators.id("blasting/copper_ingot"));
        // Gold Ingot
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(AGSingletons.GOLD_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.GOLD_INGOT),
                        0.5F, 100
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.GOLD_DUST))
                .save(recipeOutput, AppliedGenerators.id("blasting/gold_ingot"));
        // Netherite Ingot
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(AGSingletons.NETHERITE_DUST),
                        RecipeCategory.MISC,
                        new ItemStack(Items.NETHERITE_INGOT),
                        1F, 100
                )
                .unlockedBy(HAS_ITEM, has(AGSingletons.NETHERITE_DUST))
                .save(recipeOutput, AppliedGenerators.id("blasting/netherite_ingot"));


        // Inscriber Recipes
        // Inscriber Origination Press
        InscriberRecipeBuilder.inscribe(AEItems.FORMATION_CORE, AGSingletons.ORIGINATION_PRESS, 1)
                .setTop(Ingredient.of(AEItems.CALCULATION_PROCESSOR_PRESS))
                .setBottom(Ingredient.of(AEItems.ENGINEERING_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.PRESS)
                .save(recipeOutput, AppliedGenerators.id("inscriber/origination_press"));
        // Ember Dust
        InscriberRecipeBuilder.inscribe(AGSingletons.EMBER_CRYSTAL, AGSingletons.EMBER_DUST, 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/ember_dust"));
        // Ignix Dust
        InscriberRecipeBuilder.inscribe(AGSingletons.IGNIX_CRYSTAL, AGSingletons.IGNIX_DUST, 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/ignix_dust"));
        // Origination Circuit
        InscriberRecipeBuilder.inscribe(AGSingletons.EMBER_CRYSTAL, AGSingletons.ORIGINATION_PRINT, 1)
                .setTop(Ingredient.of(AGSingletons.ORIGINATION_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/printed_origination_processor"));
        // Origination Processor
        InscriberRecipeBuilder.inscribe(ConventionTags.REDSTONE, AGSingletons.ORIGINATION_PROCESSOR, 1)
                .setTop(Ingredient.of(AGSingletons.ORIGINATION_PRINT))
                .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                .setMode(InscriberProcessType.PRESS)
                .save(recipeOutput, AppliedGenerators.id("inscriber/origination_processor"));
        // Inscriber Origination Press (Duplicate)
        InscriberRecipeBuilder.inscribe(Items.IRON_BLOCK, AGSingletons.ORIGINATION_PRESS, 1)
                .setTop(Ingredient.of(AGSingletons.ORIGINATION_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/origination_press_duplicate"));
        // Gold Dust
        InscriberRecipeBuilder.inscribe(Items.GOLD_INGOT, AGSingletons.GOLD_DUST, 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/gold_dust"));
        // Copper Dust
        InscriberRecipeBuilder.inscribe(Items.COPPER_INGOT, AGSingletons.COPPER_DUST, 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/copper_dust"));
        // Netherite Dust
        InscriberRecipeBuilder.inscribe(Items.NETHERITE_INGOT, AGSingletons.NETHERITE_DUST, 1)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AppliedGenerators.id("inscriber/netherite_dust"));

        // Charger Recipes
        // Charged Ember Crystal
        ChargerRecipeBuilder.charge(recipeOutput, AppliedGenerators.id("charger/charged_ember_crystal"), AGSingletons.EMBER_CRYSTAL, AGSingletons.EMBER_CRYSTAL_CHARGED);

        // Crystal Assembler Recipes
        // Ember Crystal
        CrystalAssemblerRecipeBuilder.assemble(AGSingletons.EMBER_CRYSTAL, 8)
                .input(AEItems.FLUIX_CRYSTAL, 4)
                .input(Items.GUNPOWDER, 4)
                .input(Items.BLAZE_POWDER, 4)
                .fluid(Fluids.LAVA, 100)
                .save(recipeOutput, AppliedGenerators.id("assembler/ember_crystal"));
        // Ignix Crystal
        CrystalAssemblerRecipeBuilder.assemble(AGSingletons.IGNIX_CRYSTAL, 8)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 4)
                .input(Items.REDSTONE, 4)
                .input(Items.QUARTZ, 4)
                .fluid(Fluids.LAVA, 100)
                .save(recipeOutput, AppliedGenerators.id("assembler/ignix_crystal"));
        // Origination Processor
        CrystalAssemblerRecipeBuilder.assemble(AGSingletons.ORIGINATION_PROCESSOR, 4)
                .input(AGSingletons.ORIGINATION_PRINT, 4)
                .input(AEItems.SILICON_PRINT, 4)
                .input(ConventionTags.REDSTONE, 4)
                .save(recipeOutput, AppliedGenerators.id("assembler/origination_processor"));

        // Circuit Slicer Recipes
        // Printed Origination Circuit
        CircuitCutterRecipeBuilder.cut(AGSingletons.ORIGINATION_PRINT, 4)
                .input(AGSingletons.EMBER_BLOCK)
                .save(recipeOutput, AppliedGenerators.id("cutter/printed_origination_processor"));

        // Crystal Fixer Recipes
        // Chipped Budding Ember
        CrystalFixerRecipeBuilder.fixer(AGSingletons.BUDDING_EMBER_DAMAGED, AGSingletons.BUDDING_EMBER_CHIPPED)
                .chance(0.4)
                .fuel(AGSingletons.EMBER_CRYSTAL_CHARGED)
                .save(recipeOutput, AppliedGenerators.id("fixer/chipped_budding_ember"));
        // Flawed Budding Ember
        CrystalFixerRecipeBuilder.fixer(AGSingletons.BUDDING_EMBER_CHIPPED, AGSingletons.BUDDING_EMBER_FLAWED)
                .chance(0.4)
                .fuel(AGSingletons.EMBER_CRYSTAL_CHARGED)
                .save(recipeOutput, AppliedGenerators.id("fixer/flawed_budding_ember"));
        // Flawless Budding Ember
        CrystalFixerRecipeBuilder.fixer(AGSingletons.BUDDING_EMBER_FLAWED, AGSingletons.BUDDING_EMBER_FLAWLESS)
                .chance(0.01)
                .fuel(AGSingletons.EMBER_CRYSTAL_CHARGED)
                .save(recipeOutput, AppliedGenerators.id("fixer/flawless_budding_ember"));

        // Reaction Chamber Recipes
        // Ember Crystal
        ReactionChamberRecipeBuilder.react(AGSingletons.EMBER_CRYSTAL, 64, 200000)
                .input(AEItems.FLUIX_CRYSTAL, 16)
                .input(Items.GUNPOWDER, 16)
                .input(Items.BLAZE_POWDER, 16)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("reaction/ember_crystal"));
        // Ember Crystal (Duplicate)
        ReactionChamberRecipeBuilder.react(AGSingletons.EMBER_CRYSTAL, 64, 1000000)
                .input(AEItems.FLUIX_CRYSTAL, 32)
                .input(AGSingletons.EMBER_DUST, 32)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("reaction/ember_crystal_duplicate"));
        // Charged Ember Crystal
        ReactionChamberRecipeBuilder.react(AGSingletons.EMBER_CRYSTAL_CHARGED, 64, 1300000)
                .input(AGSingletons.EMBER_CRYSTAL, 64)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("reaction/charged_ember_crystal"));
        // Ignix Crystal
        ReactionChamberRecipeBuilder.react(AGSingletons.IGNIX_CRYSTAL, 64, 200000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 16)
                .input(Items.REDSTONE, 16)
                .input(Items.QUARTZ, 16)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("reaction/ignix_crystal"));
        // Ignix Crystal (Duplicate)
        ReactionChamberRecipeBuilder.react(AGSingletons.IGNIX_CRYSTAL, 64, 1000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 32)
                .input(AGSingletons.IGNIX_DUST, 32)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("reaction/ignix_crystal_duplicate"));

        // Genesis Synthesizer Recipes
        // Damaged Budding Ember
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.BUDDING_EMBER_DAMAGED, 1, 100000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 2)
                .input(AGSingletons.EMBER_BLOCK)
                .input(AGSingletons.EMBER_CRYSTAL)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/budding_ember_damaged"));
        // Chipped Budding Ember
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.BUDDING_EMBER_CHIPPED, 1, 100000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 2)
                .input(AGSingletons.BUDDING_EMBER_DAMAGED)
                .input(AGSingletons.EMBER_CRYSTAL)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/budding_ember_chipped"));
        // Flawed Budding Ember
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.BUDDING_EMBER_FLAWED, 1, 100000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 2)
                .input(AGSingletons.BUDDING_EMBER_CHIPPED)
                .input(AGSingletons.EMBER_CRYSTAL)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/budding_ember_flawed"));
        // Flawless Budding Ember
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.BUDDING_EMBER_FLAWLESS, 1, 1000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 100)
                .input(AGSingletons.BUDDING_EMBER_FLAWED)
                .input(AGSingletons.EMBER_CRYSTAL)
                .fluid(Fluids.LAVA, 10000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/budding_ember_flawless"));
        // Insulating Resin
        GenesisSynthesizerRecipeBuilder.synthesize(AFSingletons.INSULATING_RESIN, 1, 10000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 1)
                .input(Items.SLIME_BALL)
                .input(AEItems.SILICON)
                .input(AEItems.SKY_DUST)
                .fluid(Fluids.WATER, 100)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/insulating_resin"));
        // Insulating Resin (Duplicate)
        GenesisSynthesizerRecipeBuilder.synthesize(AFSingletons.INSULATING_RESIN, 64, 800000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 4)
                .input(AFSingletons.INSULATING_RESIN, 32)
                .input(AEItems.SILICON, 32)
                .input(AEItems.SKY_DUST, 32)
                .fluid(Fluids.WATER, 10000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/insulating_resin_duplicate"));
        // Fluix ME Covered Cable
        GenesisSynthesizerRecipeBuilder.synthesize(AEParts.COVERED_CABLE.item(AEColor.TRANSPARENT), 16, 8000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 1)
                .input(AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT), 16)
                .input(AEItems.SILICON, 8)
                .fluid(Fluids.WATER, 200)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/covered_cable"));
        // Fluix ME Smart Cable
        GenesisSynthesizerRecipeBuilder.synthesize(AEParts.SMART_CABLE.item(AEColor.TRANSPARENT), 16, 8000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 1)
                .input(AEParts.COVERED_CABLE.item(AEColor.TRANSPARENT), 16)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 8)
                .fluid(Fluids.WATER, 200)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/smart_cable"));
        // Cable Anchor
        GenesisSynthesizerRecipeBuilder.synthesize(AEParts.CABLE_ANCHOR.asItem(), 32, 1000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 1)
                .input(AETags.METAL_INGOTS, 4)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL, 2)
                .fluid(Fluids.WATER, 100)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/cable_anchor"));
        // Stack Processing Card
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.STACK_PROCESSING_CARD, 1, 500000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 200)
                .input(AEItems.ADVANCED_CARD)
                .input(Items.NETHERITE_BLOCK)
                .fluid(Fluids.LAVA, 5000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/stack_processing_card"));
        // Singularity (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.SINGULARITY, 1, 1000000)
                .input(AEItems.MATTER_BALL, 64)
                .fluid(Fluids.LAVA, 100)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/singularity"));
        // Singularity (Duplicate)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.SINGULARITY, 2, 10000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 24)
                .input(AEItems.SINGULARITY)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/singularity_duplicate"));
        // Lava
        GenesisSynthesizerRecipeBuilder.synthesize(Fluids.LAVA, 1000, 8000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 4)
                .input(AGSingletons.EMBER_DUST, 4)
                .input(Items.STONE, 1)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/lava"));
        // Charged Certus Quartz Crystal (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 64, 1300000)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL, 64)
                .fluid(Fluids.WATER, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/charged_certus_quartz_crystal"));
        // Certus Quartz Crystal (Duplicate) (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.CERTUS_QUARTZ_CRYSTAL, 64, 50000)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 16)
                .input(AEItems.CERTUS_QUARTZ_DUST, 16)
                .fluid(Fluids.WATER, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/certus_quartz_crystal_duplicate"));
        // Fluix Crystal (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.FLUIX_CRYSTAL, 64, 200000)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 16)
                .input(Items.REDSTONE, 16)
                .input(Items.QUARTZ, 16)
                .fluid(Fluids.WATER, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/fluix_crystal"));
        // Fluix Crystal (Duplicate) (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(AEItems.FLUIX_CRYSTAL, 64, 100000)
                .input(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 32)
                .input(AEItems.FLUIX_DUST, 32)
                .fluid(Fluids.WATER, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/fluix_crystal_duplicate"));
        // Ember Crystal
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.EMBER_CRYSTAL, 64, 200000)
                .input(AEItems.FLUIX_CRYSTAL, 16)
                .input(Items.GUNPOWDER, 16)
                .input(Items.BLAZE_POWDER, 16)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/ember_crystal"));
        // Ember Crystal (Duplicate)
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.EMBER_CRYSTAL, 64, 1000000)
                .input(AEItems.FLUIX_CRYSTAL, 32)
                .input(AGSingletons.EMBER_DUST, 32)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/ember_crystal_duplicate"));
        // Charged Ember Crystal
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.EMBER_CRYSTAL_CHARGED, 64, 1300000)
                .input(AGSingletons.EMBER_CRYSTAL, 64)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/charged_ember_crystal"));
        // Ignix Crystal
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.IGNIX_CRYSTAL, 64, 200000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 16)
                .input(Items.REDSTONE, 16)
                .input(Items.QUARTZ, 16)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/ignix_crystal"));
        // Ignix Crystal (Duplicate)
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.IGNIX_CRYSTAL, 64, 1000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 32)
                .input(AGSingletons.IGNIX_DUST, 32)
                .fluid(Fluids.LAVA, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/ignix_crystal_duplicate"));
        // Entro Crystal (Duplicate) (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(EAESingletons.ENTRO_CRYSTAL, 64, 100000)
                .input(EAESingletons.ENTRO_DUST, 32)
                .input(AEItems.FLUIX_CRYSTAL, 32)
                .fluid(Fluids.WATER, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/entro_crystal"));
        // Entro Infused Ingot (From Reaction Chamber)
        GenesisSynthesizerRecipeBuilder.synthesize(EAESingletons.ENTRO_INGOT, 64, 500000)
                .input(EAESingletons.ENTRO_CRYSTAL, 32)
                .input(Items.GOLD_INGOT, 32)
                .input(Items.LAPIS_LAZULI, 32)
                .fluid(Fluids.WATER, 500)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/entro_infused_ingot"));
        // Advanced Resonance Generator
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.ADVANCED_RESONANCE_GENERATOR, 1, 10000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 1)
                .input(AGTags.CRYSTAL_RESONANCE_GENERATOR, 1)
                .input(AGSingletons.IGNIX_CRYSTAL, 1)
                .input(Items.AMETHYST_SHARD, 2)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/advanced_resonance_generator"));
        // Electron-Degenerate Core
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.ELECTRON_DEGENERATE_CORE, 1, 250000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 2)
                .input(AEBlocks.QUARTZ_BLOCK, 8)
                .input(AEItems.FLUIX_CRYSTAL, 4)
                .fluid(Fluids.LAVA, 50)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/electron_degenerate_core"));
        // Neutron-Degenerate Core
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.NEUTRON_DEGENERATE_CORE, 1, 500000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 4)
                .input(AGSingletons.ELECTRON_DEGENERATE_CORE, 8)
                .input(AGSingletons.IGNIX_CRYSTAL, 4)
                .fluid(Fluids.LAVA, 100)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/neutron_degenerate_core"));
        // Quark-Degenerate Core
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.QUARK_DEGENERATE_CORE, 1, 2000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 8)
                .input(AGSingletons.NEUTRON_DEGENERATE_CORE, 8)
                .input(AEItems.SINGULARITY, 4)
                .fluid(Fluids.LAVA, 200)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/quark_degenerate_core"));
        // 1³ Spatial Collapse Component
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1, 1, 1000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 8)
                .input(AGSingletons.ELECTRON_DEGENERATE_CORE, 4)
                .input(AGSingletons.IGNIX_CRYSTAL, 4)
                .input(AEItems.ENGINEERING_PROCESSOR)
                .fluid(Fluids.LAVA, 1000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/spatial_collapse_component_1"));
        // 2³ Spatial Collapse Component
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2, 1, 5000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 32)
                .input(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1, 4)
                .input(AGSingletons.NEUTRON_DEGENERATE_CORE, 16)
                .input(AEItems.ENGINEERING_PROCESSOR)
                .fluid(Fluids.LAVA, 4000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/spatial_collapse_component_2"));
        // 4³ Spatial Collapse Component
        GenesisSynthesizerRecipeBuilder.synthesize(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4, 1, 10000000)
                .input(AGSingletons.EMBER_CRYSTAL_CHARGED, 256)
                .input(AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2, 4)
                .input(AGSingletons.QUARK_DEGENERATE_CORE, 64)
                .input(AEItems.ENGINEERING_PROCESSOR)
                .fluid(Fluids.LAVA, 10000)
                .save(recipeOutput, AppliedGenerators.id("synthesizer/spatial_collapse_component_4"));


        // World Transformation Recipes
        // Ember Crystal (Duplicate)
        TransformRecipeBuilder.transform(
                recipeOutput,
                AppliedGenerators.id("transform/ember_crystal_duplicate"),
                AGSingletons.EMBER_CRYSTAL, 1,
                TransformCircumstance.fluid(FluidTags.LAVA),
                Ingredient.of(AEItems.FLUIX_CRYSTAL),
                Ingredient.of(AGSingletons.EMBER_DUST)
        );
        // Ember Crystal
        TransformRecipeBuilder.transform(
                recipeOutput,
                AppliedGenerators.id("transform/ember_crystal"),
                AGSingletons.EMBER_CRYSTAL, 2,
                TransformCircumstance.fluid(FluidTags.LAVA),
                Ingredient.of(AEItems.FLUIX_CRYSTAL),
                Ingredient.of(Items.GUNPOWDER),
                Ingredient.of(Items.BLAZE_POWDER)
        );
        // Ignix Crystal (Duplicate)
        TransformRecipeBuilder.transform(
                recipeOutput,
                AppliedGenerators.id("transform/ignix_crystal_duplicate"),
                AGSingletons.IGNIX_CRYSTAL, 1,
                TransformCircumstance.fluid(FluidTags.LAVA),
                Ingredient.of(AGSingletons.EMBER_CRYSTAL_CHARGED),
                Ingredient.of(AGSingletons.IGNIX_DUST)
        );
        // Ignix Crystal
        TransformRecipeBuilder.transform(
                recipeOutput,
                AppliedGenerators.id("transform/ignix_crystal"),
                AGSingletons.IGNIX_CRYSTAL, 2,
                TransformCircumstance.fluid(FluidTags.LAVA),
                Ingredient.of(AGSingletons.EMBER_CRYSTAL_CHARGED),
                Ingredient.of(Items.REDSTONE),
                Ingredient.of(Items.QUARTZ)
        );

        // Mekanism Recipes
        if (GlodUtil.checkMod(ModConstants.MEK)) {
            // Crushing Recipes
            // Ember Dust
            ItemStackToItemStackRecipeBuilder.crushing(ItemStackIngredient.of(SizedIngredient.of(AGSingletons.EMBER_CRYSTAL, 1)), new ItemStack(AGSingletons.EMBER_DUST))
                    .build(recipeOutput.withConditions(new ModLoadedCondition(ModConstants.MEK)), AppliedGenerators.id("mekanism/crushing/ember_dust"));
            // Ignix Dust
            ItemStackToItemStackRecipeBuilder.crushing(ItemStackIngredient.of(SizedIngredient.of(AGSingletons.IGNIX_CRYSTAL, 1)), new ItemStack(AGSingletons.IGNIX_DUST))
                    .build(recipeOutput.withConditions(new ModLoadedCondition(ModConstants.MEK)), AppliedGenerators.id("mekanism/crushing/ignix_dust"));
        }

        // Cell Disassembly Recipes
        this.addCellDisassembly(recipeOutput, "spatial_collapse_cell_1", AGSingletons.SPATIAL_COLLAPSE_CELL_1, AGSingletons.SPATIAL_COLLAPSE_COMPONENT_1);
        this.addCellDisassembly(recipeOutput, "spatial_collapse_cell_2", AGSingletons.SPATIAL_COLLAPSE_CELL_2, AGSingletons.SPATIAL_COLLAPSE_COMPONENT_2);
        this.addCellDisassembly(recipeOutput, "spatial_collapse_cell_4", AGSingletons.SPATIAL_COLLAPSE_CELL_4, AGSingletons.SPATIAL_COLLAPSE_COMPONENT_4);
    }

    private void addCellDisassembly(RecipeOutput recipeOutput, String name, Item cell, Item component) {
        recipeOutput.accept(
                AppliedGenerators.id("cell_disassembly/" + name),
                new StorageCellDisassemblyRecipe(cell,
                        List.of(new ItemStack(AGSingletons.SPATIAL_COLLAPSE_CELL_HOUSING), new ItemStack(component))
                ),
                null
        );
    }
}
