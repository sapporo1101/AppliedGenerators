package io.github.sapporo1101.appgen.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.sapporo1101.appgen.common.blocks.DegenerateCoreBlock;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Shadow
    private BlockState blockState;

    @ModifyReturnValue(method = "getDefaultGravity", at = @At("RETURN"))
    private double appgen$scaleDegenerateCoreGravity(double original) {
        if (this.blockState != null && this.blockState.getBlock() instanceof DegenerateCoreBlock) {
            return original * DegenerateCoreBlock.GRAVITY_MULTIPLIER;
        }
        return original;
    }
}
