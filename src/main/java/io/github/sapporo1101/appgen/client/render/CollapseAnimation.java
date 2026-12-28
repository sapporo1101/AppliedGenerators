package io.github.sapporo1101.appgen.client.render;

final class CollapseAnimation {
    static final float CYCLE_TICKS = 64F;
    static final float FLATTENED_AT = 0.39F;
    static final float FOLDED_AT = 0.61F;

    static final Easing SPEED_UP = cubicBezier(0.8F, 0F, 1F, 0.5F);
    static final Easing SLAM = cubicBezier(0.9F, 0F, 1F, 0.7F);
    static final Easing SETTLE = cubicBezier(0F, 0.6F, 0.3F, 1F);

    private static final float SHEET = 0.03F;
    private static final float BAR = 0.085F;

    private static final Key[] KEYS = {
            new Key(0F, new Shape(0.92F, 0.92F, 0.92F, 0F, 0F, 0F), SETTLE),
            new Key(0.06F, new Shape(1F, 1F, 1F, 0F, 0F, 0F), SPEED_UP),
            new Key(0.34F, new Shape(0.96F, 1.12F, 0.96F, 0F, 230F, 0F), SLAM),
            new Key(FLATTENED_AT, new Shape(1.1F, SHEET, 1.1F, 0F, 360F, 0F), SETTLE),
            new Key(0.44F, new Shape(1F, SHEET, 1F, 0F, 390F, 0F), SPEED_UP),
            new Key(0.56F, new Shape(1F, SHEET, 1F, 80F, 430F, 40F), SLAM),
            new Key(FOLDED_AT, new Shape(1.1F, BAR, BAR, 90F, 450F, 45F), SETTLE),
            new Key(0.66F, new Shape(1F, BAR, BAR, 90F, 477F, 45F), SPEED_UP),
            new Key(0.76F, new Shape(1F, BAR, BAR, 90F, 620F, 45F), SLAM),
            new Key(0.80F, new Shape(0.1F, 0.1F, 0.1F, 90F, 720F, 45F), SETTLE),
            new Key(0.83F, new Shape(0.2F, 0.2F, 0.2F, 90F, 740F, 45F), SPEED_UP),
            new Key(0.87F, new Shape(0F, 0F, 0F, 90F, 760F, 45F), SETTLE)
    };

    private static final float[][] GLOW = {{0F, 1F}, {0.12F, 0F}, {0.32F, 0F}, {FLATTENED_AT, 1F}, {0.47F, 0.35F}, {0.56F, 0.4F}, {FOLDED_AT, 1F}};
    private static final float[][] AFTERIMAGE = {{0.30F, 0F}, {0.36F, 1F}, {0.84F, 1F}, {0.87F, 0F}};
    private static final float[][] BEAM_ALPHA = {{0.795F, 0F}, {0.81F, 1F}, {0.84F, 1F}, {0.94F, 0F}};
    private static final float[][] BEAM_WIDTH = {{0.795F, 0.2F}, {0.81F, 1F}, {0.84F, 0.8F}, {0.94F, 0.05F}};
    private static final float[][] BEAM_HEIGHT = {{0.795F, 0.05F}, {0.81F, 0.5F}, {0.84F, 1F}};

    private CollapseAnimation() {
    }

    static Shape shape(float t) {
        for (int i = 1; i < KEYS.length; i++) {
            Key to = KEYS[i];
            if (t < to.time) {
                Key from = KEYS[i - 1];
                return from.shape.lerp(to.shape, from.easing.apply((t - from.time) / (to.time - from.time)));
            }
        }
        return KEYS[KEYS.length - 1].shape;
    }

    static float glow(float t) {
        return track(GLOW, t);
    }

    static float afterimage(float t) {
        return track(AFTERIMAGE, t);
    }

    static float beamAlpha(float t) {
        return track(BEAM_ALPHA, t);
    }

    static float beamWidth(float t) {
        return track(BEAM_WIDTH, t);
    }

    static float beamHeight(float t) {
        return track(BEAM_HEIGHT, t);
    }

    private static float track(float[][] keys, float t) {
        if (t <= keys[0][0]) return keys[0][1];
        for (int i = 1; i < keys.length; i++) {
            if (t < keys[i][0]) {
                float[] from = keys[i - 1];
                return lerp((t - from[0]) / (keys[i][0] - from[0]), from[1], keys[i][1]);
            }
        }
        return keys[keys.length - 1][1];
    }

    private static float lerp(float amount, float from, float to) {
        return from + (to - from) * amount;
    }

    private static Easing cubicBezier(float x1, float y1, float x2, float y2) {
        return progress -> {
            float low = 0F;
            float high = 1F;
            for (int i = 0; i < 16; i++) {
                float middle = (low + high) / 2F;
                if (bezier(x1, x2, middle) < progress) {
                    low = middle;
                } else {
                    high = middle;
                }
            }
            return bezier(y1, y2, (low + high) / 2F);
        };
    }

    private static float bezier(float p1, float p2, float s) {
        float r = 1F - s;
        return 3F * r * r * s * p1 + 3F * r * s * s * p2 + s * s * s;
    }

    @FunctionalInterface
    interface Easing {
        float apply(float progress);
    }

    private record Key(float time, Shape shape, Easing easing) {
    }

    record Shape(float x, float y, float z, float rotX, float rotY, float turn) {
        private Shape lerp(Shape to, float amount) {
            return new Shape(
                    CollapseAnimation.lerp(amount, this.x, to.x),
                    CollapseAnimation.lerp(amount, this.y, to.y),
                    CollapseAnimation.lerp(amount, this.z, to.z),
                    CollapseAnimation.lerp(amount, this.rotX, to.rotX),
                    CollapseAnimation.lerp(amount, this.rotY, to.rotY),
                    CollapseAnimation.lerp(amount, this.turn, to.turn)
            );
        }

        boolean isGone() {
            return this.x < 0.001F;
        }
    }
}
