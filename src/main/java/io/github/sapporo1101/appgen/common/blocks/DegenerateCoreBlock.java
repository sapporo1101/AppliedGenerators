package io.github.sapporo1101.appgen.common.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static appeng.block.AEBaseBlock.metalProps;

public abstract class DegenerateCoreBlock extends FallingBlock {
    public static final double GRAVITY_MULTIPLIER = 4.0;

    private final int tier;
    private final double exponent;
    private final int dustColor;

    protected DegenerateCoreBlock(Properties props, int tier, double exponent, int dustColor) {
        super(props);
        this.tier = tier;
        this.exponent = exponent;
        this.dustColor = dustColor;
    }

    private static Properties coreProps() {
        return metalProps().strength(5.0F, 12.0F).sound(SoundType.HEAVY_CORE);
    }

    public double getExponent() {
        return this.exponent;
    }

    public int getAccentColor() {
        return this.dustColor;
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        // NO-OP
    }

    @Override
    public int getDustColor(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return this.dustColor;
    }

    @Override
    protected void falling(@NotNull FallingBlockEntity entity) {
        final float FALL_DAMAGE_PER_DISTANCE = 4.0F;
        final int FALL_DAMAGE_MAX = 20;
        entity.setHurtsEntities(FALL_DAMAGE_PER_DISTANCE, FALL_DAMAGE_MAX);
    }

    @Override
    public void onLand(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                       @NotNull BlockState replaceableState, @NotNull FallingBlockEntity fallingBlock) {
        int fallDistance = Math.max(1, fallingBlock.getStartPos().getY() - pos.getY());
        if (!fallingBlock.isSilent()) this.playImpactSound(level, pos, 1.0F);
        this.spawnLandingParticles(level, pos, fallDistance);
    }

    @Override
    public void onBrokenAfterFall(@NotNull Level level, @NotNull BlockPos pos, @NotNull FallingBlockEntity fallingBlock) {
        if (!fallingBlock.isSilent()) this.playImpactSound(level, pos, 0.7F);
    }

    private void playImpactSound(Level level, BlockPos pos, float volumeScale) {
        float jitter = (level.getRandom().nextFloat() - 0.5F) * 0.04F;

        float corePitch = Mth.clamp(0.72F + jitter, 0.50F, 1.0F);
        level.playSound(null, pos, SoundEvents.HEAVY_CORE_PLACE, SoundSource.BLOCKS, volumeScale, corePitch);

        float subPitch = Mth.clamp(0.62F + jitter, 0.50F, 1.0F);
        level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F * volumeScale, subPitch);
    }

    private void spawnLandingParticles(Level level, BlockPos pos, int fallDistance) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        BlockState groundState = level.getBlockState(pos.below());
        if (groundState.isAir()) return;
        int tierIndex = Math.max(0, this.tier - 1);
        float heightFactor = Mth.clamp((fallDistance - 1) / 10.0F, 0.0F, 1.0F);
        int count = 6 + tierIndex * 3 + Math.round(heightFactor * 14.0F);
        double spread = 0.4 + 0.15 * heightFactor;
        double speed = 0.08 + 0.06 * heightFactor;
        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, groundState),
                pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, count, spread, 0.05, spread, speed
        );
    }

    public static class Electron extends DegenerateCoreBlock {
        public static final MapCodec<Electron> CODEC = simpleCodec(Electron::new);

        public Electron() {
            this(coreProps());
        }

        private Electron(Properties props) {
            super(props, 1, 1.05, 0x7FD4FF);
        }

        @Override
        protected @NotNull MapCodec<? extends FallingBlock> codec() {
            return CODEC;
        }
    }

    public static class Neutron extends DegenerateCoreBlock {
        public static final MapCodec<Neutron> CODEC = simpleCodec(Neutron::new);

        public Neutron() {
            this(coreProps());
        }

        private Neutron(Properties props) {
            super(props, 2, 1.10, 0xB88CFF);
        }

        @Override
        protected @NotNull MapCodec<? extends FallingBlock> codec() {
            return CODEC;
        }
    }

    public static class Quark extends DegenerateCoreBlock {
        public static final MapCodec<Quark> CODEC = simpleCodec(Quark::new);

        public Quark() {
            this(coreProps());
        }

        private Quark(Properties props) {
            super(props, 3, 1.15, 0xFF6B8B);
        }

        @Override
        protected @NotNull MapCodec<? extends FallingBlock> codec() {
            return CODEC;
        }
    }
}
