package io.github.sapporo1101.appgen.xmod.extendedae;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.Upgrades;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.glodblock.github.extendedae.recipe.CircuitCutterRecipe;
import com.glodblock.github.extendedae.recipe.CrystalAssemblerRecipe;
import com.glodblock.github.extendedae.recipe.PulverizerRecipe;
import io.github.sapporo1101.appgen.common.AGSingletons;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public final class ExtendedAECompat {

    private ExtendedAECompat() {
    }

    public static void registerUpgrades() {
        Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.CIRCUIT_CUTTER, 1);
        Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.CRYSTAL_ASSEMBLER, 1);
        try {
            if (EAESingletons.PULVERIZER != null) {
                Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.PULVERIZER, 1);
            }
        } catch (NoSuchFieldError ignored) {
            // Older ExtendedAE versions without ME Pulverizer
        }
    }

    public static boolean hasStackCard(Object machine) {
        return machine instanceof IUpgradeableObject upgradeable
                && upgradeable.isUpgradedWith(AGSingletons.STACK_PROCESSING_CARD);
    }

    public static int getMaxBatch(Recipe<?> recipe) {
        if (recipe instanceof CircuitCutterRecipe cutter) {
            ItemStack out = cutter.output.create();
            if (out.isEmpty()) return 1;
            return Math.max(1, out.getMaxStackSize() / Math.max(1, out.getCount()));
        }
        if (recipe instanceof CrystalAssemblerRecipe assembler) {
            ItemStack out = assembler.output.create();
            if (out.isEmpty()) return 1;
            return Math.max(1, out.getMaxStackSize() / Math.max(1, out.getCount()));
        }
        if (isPulverizerRecipe(recipe)) {
            return getPulverizerMaxBatch(recipe);
        }
        return 1;
    }

    private static boolean isPulverizerRecipe(Recipe<?> recipe) {
        try {
            return recipe instanceof PulverizerRecipe;
        } catch (NoClassDefFoundError ignored) {
            return false;
        }
    }

    private static int getPulverizerMaxBatch(Recipe<?> recipe) {
        PulverizerRecipe pulv = (PulverizerRecipe) recipe;
        int maxBatch = 64;
        boolean found = false;
        for (ItemStack out : pulv.getFullOutputs()) {
            if (!out.isEmpty()) {
                found = true;
                maxBatch = Math.clamp(out.getMaxStackSize() / Math.max(1, out.getCount()), 1, maxBatch);
            }
        }
        return found ? maxBatch : 1;
    }
}
