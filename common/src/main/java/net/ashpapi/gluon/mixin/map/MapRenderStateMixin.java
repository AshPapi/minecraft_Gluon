package net.ashpapi.gluon.mixin.map;

import net.ashpapi.gluon.access.GluonMapRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = MapRenderState.class, priority = 1500)
public abstract class MapRenderStateMixin implements GluonMapRenderState {

    @Unique
    private boolean gluon$hasTransparency = true;

    @Unique
    private @Nullable Identifier gluon$atlasTexture;

    @Unique
    private float gluon$atlasU0 = 0.0F;

    @Unique
    private float gluon$atlasV0 = 0.0F;

    @Unique
    private float gluon$atlasU1 = 1.0F;

    @Unique
    private float gluon$atlasV1 = 1.0F;

    @Override
    public boolean gluon$hasTransparency() {
        return this.gluon$hasTransparency;
    }

    @Override
    public void gluon$setHasTransparency(boolean hasTransparency) {
        this.gluon$hasTransparency = hasTransparency;
    }

    @Override
    public @Nullable Identifier gluon$getAtlasTexture() {
        return this.gluon$atlasTexture;
    }

    @Override
    public float gluon$getAtlasU0() {
        return this.gluon$atlasU0;
    }

    @Override
    public float gluon$getAtlasV0() {
        return this.gluon$atlasV0;
    }

    @Override
    public float gluon$getAtlasU1() {
        return this.gluon$atlasU1;
    }

    @Override
    public float gluon$getAtlasV1() {
        return this.gluon$atlasV1;
    }

    @Override
    public void gluon$setAtlasRegion(@Nullable Identifier atlasTexture, float u0, float v0, float u1, float v1) {
        this.gluon$atlasTexture = atlasTexture;
        this.gluon$atlasU0 = u0;
        this.gluon$atlasV0 = v0;
        this.gluon$atlasU1 = u1;
        this.gluon$atlasV1 = v1;
    }
}
