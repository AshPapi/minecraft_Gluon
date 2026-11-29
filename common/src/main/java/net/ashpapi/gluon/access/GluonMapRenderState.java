package net.ashpapi.gluon.access;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface GluonMapRenderState {

    default boolean gluon$hasTransparency() {
        return true;
    }

    default void gluon$setHasTransparency(boolean hasTransparency) {
    }

    default @Nullable Identifier gluon$getAtlasTexture() {
        return null;
    }

    default float gluon$getAtlasU0() {
        return 0.0F;
    }

    default float gluon$getAtlasV0() {
        return 0.0F;
    }

    default float gluon$getAtlasU1() {
        return 1.0F;
    }

    default float gluon$getAtlasV1() {
        return 1.0F;
    }

    default void gluon$setAtlasRegion(@Nullable Identifier atlasTexture, float u0, float v0, float u1, float v1) {
    }
}
