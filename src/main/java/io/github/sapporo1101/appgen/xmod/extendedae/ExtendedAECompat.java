package io.github.sapporo1101.appgen.xmod.extendedae;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.Upgrades;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.glodblock.github.extendedae.recipe.CircuitCutterRecipe;
import com.glodblock.github.extendedae.recipe.CrystalAssemblerRecipe;
import io.github.sapporo1101.appgen.common.AGSingletons;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public final class ExtendedAECompat {

    private ExtendedAECompat() {
    }

    public static void registerUpgrades() {
        Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.CIRCUIT_CUTTER, 1);
        Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.CRYSTAL_ASSEMBLER, 1);
        Upgrades.add(AGSingletons.STACK_PROCESSING_CARD, EAESingletons.EX_INSCRIBER, 1);
    }

    public static boolean hasStackCard(Object machine) {
        return machine instanceof IUpgradeableObject upgradeable
                && upgradeable.isUpgradedWith(AGSingletons.STACK_PROCESSING_CARD);
    }

    public static int getMaxBatch(Recipe<?> recipe) {
        if (recipe instanceof CircuitCutterRecipe cutter) {
            ItemStack out = cutter.output;
            if (out.isEmpty()) return 1;
            return Math.max(1, out.getMaxStackSize() / Math.max(1, out.getCount()));
        }
        if (recipe instanceof CrystalAssemblerRecipe assembler) {
            ItemStack out = assembler.output;
            if (out.isEmpty()) return 1;
            return Math.max(1, out.getMaxStackSize() / Math.max(1, out.getCount()));
        }
        return 1;
    }
}
