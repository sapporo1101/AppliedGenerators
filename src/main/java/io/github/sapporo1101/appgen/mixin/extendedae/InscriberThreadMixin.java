package io.github.sapporo1101.appgen.mixin.extendedae;

import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import appeng.util.inv.AppEngInternalInventory;
import com.glodblock.github.extendedae.common.me.InscriberThread;
import com.glodblock.github.extendedae.common.tileentities.TileExInscriber;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.sapporo1101.appgen.common.AGSingletons;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = InscriberThread.class, remap = false)
public abstract class InscriberThreadMixin {

    @Shadow
    @Final
    private TileExInscriber host;

    @Shadow
    @Final
    private AppEngInternalInventory topItemHandler;

    @Shadow
    @Final
    private AppEngInternalInventory bottomItemHandler;

    @Shadow
    @Final
    private AppEngInternalInventory sideItemHandler;

    @Shadow
    public abstract @Nullable InscriberRecipe getTask();

    @Shadow
    private void setProcessingTime(int processingTime) {
    }

    @ModifyVariable(
            method = "lambda$tick$1(Lappeng/api/networking/IGrid;)V",
            at = @At("STORE"),
            ordinal = 1
    )
    private int appgen$scalePowerConsumption(int powerConsumption) {
        if (this.host.getUpgrades().isInstalled(AGSingletons.STACK_PROCESSING_CARD)) {
            InscriberRecipe task = this.getTask();
            int multiplier = 64;
            if (task != null) {
                ItemStack result = task.getResultItem();
                if (!result.isEmpty()) {
                    multiplier = Math.max(1, result.getMaxStackSize() / Math.max(1, result.getCount()));
                }
            }
            return powerConsumption * multiplier;
        }
        return powerConsumption;
    }

    @WrapOperation(
            method = "tick()Lappeng/api/networking/ticking/TickRateModulation;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/glodblock/github/extendedae/common/me/InscriberThread;getTask()Lappeng/recipes/handlers/InscriberRecipe;",
                    ordinal = 0
            )
    )
    private @Nullable InscriberRecipe appgen$batchInscribe(InscriberThread instance, Operation<InscriberRecipe> original) {
        if (!this.host.getUpgrades().isInstalled(AGSingletons.STACK_PROCESSING_CARD)) {
            return original.call(instance);
        }

        InscriberRecipe out = original.call(instance);
        if (out != null) {
            ItemStack result = out.getResultItem();
            int batchCount = this.appgen$computeBatchCount(out, result);
            if (batchCount > 0) {
                ItemStack batchOutput = result.copyWithCount(result.getCount() * batchCount);
                if (this.sideItemHandler.insertItem(1, batchOutput, false).isEmpty()) {
                    this.setProcessingTime(0);
                    if (out.getProcessType() == InscriberProcessType.PRESS) {
                        if (!this.topItemHandler.getStackInSlot(0).isEmpty()) {
                            this.topItemHandler.extractItem(0, batchCount, false);
                        }
                        if (!this.bottomItemHandler.getStackInSlot(0).isEmpty()) {
                            this.bottomItemHandler.extractItem(0, batchCount, false);
                        }
                    }
                    this.sideItemHandler.extractItem(0, batchCount, false);
                }
            }
        }
        return null;
    }

    @Unique
    private int appgen$computeBatchCount(InscriberRecipe recipe, ItemStack result) {
        if (result.isEmpty()) return 0;

        ItemStack middle = this.sideItemHandler.getStackInSlot(0);
        if (middle.isEmpty()) return 0;

        int maxByInputs = middle.getCount();
        if (recipe.getProcessType() == InscriberProcessType.PRESS) {
            ItemStack top = this.topItemHandler.getStackInSlot(0);
            if (!top.isEmpty()) {
                maxByInputs = Math.min(maxByInputs, top.getCount());
            }
            ItemStack bottom = this.bottomItemHandler.getStackInSlot(0);
            if (!bottom.isEmpty()) {
                maxByInputs = Math.min(maxByInputs, bottom.getCount());
            }
        }

        ItemStack existingOutput = this.sideItemHandler.getStackInSlot(1);
        int outputCap = Math.min(result.getMaxStackSize(), this.sideItemHandler.getSlotLimit(1));
        int availableSpace;
        if (existingOutput.isEmpty()) {
            availableSpace = outputCap;
        } else if (ItemStack.isSameItemSameComponents(existingOutput, result)) {
            availableSpace = Math.max(0, outputCap - existingOutput.getCount());
        } else {
            return 0;
        }

        int maxByOutput = availableSpace / Math.max(1, result.getCount());
        return Math.min(maxByInputs, maxByOutput);
    }
}
