package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.lang.ref.WeakReference;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkyRenderer.class, priority = 1500)
public abstract class SkyRendererMixin {

    @Unique
    private WeakReference<ClientLevel> gluon$lastLevel = new WeakReference<>(null);

    @Unique
    private int gluon$lastEpoch = -1;

    @Unique
    private long gluon$lastGameTime = Long.MIN_VALUE;

    @Unique
    private int gluon$lastQuartX = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastQuartY = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastQuartZ = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastRainBits;

    @Unique
    private int gluon$lastSubTick = Integer.MIN_VALUE;

    @Unique
    private boolean gluon$frameCacheHit;

    @Unique
    private Object gluon$cachedSkyColor;

    @Unique
    private Object gluon$cachedSunriseColor;

    @Unique
    private Object gluon$cachedStarBrightness;

    @Unique
    private Object gluon$cachedMoonPhase;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void gluon$prepareSkyColorCache(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (level == null || camera == null || level.isThundering()) {
            this.gluon$frameCacheHit = false;
            this.gluon$cachedSkyColor = null;
            this.gluon$cachedSunriseColor = null;
            this.gluon$cachedStarBrightness = null;
            this.gluon$cachedMoonPhase = null;
            return;
        }
        int epoch = GluonClientCaches.epoch();
        long gameTime = level.getGameTime();
        BlockPos pos = camera.blockPosition();
        int qx = pos.getX() >> 2;
        int qy = pos.getY() >> 2;
        int qz = pos.getZ() >> 2;
        int rainBits = Float.floatToRawIntBits(level.getRainLevel(1.0F));
        int subTick = (int) (partialTick * 8.0F);

        if (this.gluon$lastEpoch == epoch
                && this.gluon$lastLevel.get() == level
                && this.gluon$lastGameTime == gameTime
                && this.gluon$lastSubTick == subTick
                && this.gluon$lastQuartX == qx
                && this.gluon$lastQuartY == qy
                && this.gluon$lastQuartZ == qz
                && this.gluon$lastRainBits == rainBits) {
            this.gluon$frameCacheHit = true;
            return;
        }

        this.gluon$lastEpoch = epoch;
        this.gluon$lastLevel = new WeakReference<>(level);
        this.gluon$lastGameTime = gameTime;
        this.gluon$lastSubTick = subTick;
        this.gluon$lastQuartX = qx;
        this.gluon$lastQuartY = qy;
        this.gluon$lastQuartZ = qz;
        this.gluon$lastRainBits = rainBits;
        this.gluon$frameCacheHit = false;
        this.gluon$cachedSkyColor = null;
        this.gluon$cachedSunriseColor = null;
        this.gluon$cachedStarBrightness = null;
        this.gluon$cachedMoonPhase = null;
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;"
        )
    )
    private Object gluon$cachedSkyAttributes(
            EnvironmentAttributeProbe probe,
            EnvironmentAttribute<?> attribute,
            float partialTick,
            Operation<Object> original
    ) {
        if (attribute == EnvironmentAttributes.SKY_COLOR) {
            if (this.gluon$frameCacheHit && this.gluon$cachedSkyColor != null) {
                return this.gluon$cachedSkyColor;
            }
            Object val = original.call(probe, attribute, partialTick);
            this.gluon$cachedSkyColor = val;
            return val;
        }
        if (attribute == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) {
            if (this.gluon$frameCacheHit && this.gluon$cachedSunriseColor != null) {
                return this.gluon$cachedSunriseColor;
            }
            Object val = original.call(probe, attribute, partialTick);
            this.gluon$cachedSunriseColor = val;
            return val;
        }
        if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) {
            if (this.gluon$frameCacheHit && this.gluon$cachedStarBrightness != null) {
                return this.gluon$cachedStarBrightness;
            }
            Object val = original.call(probe, attribute, partialTick);
            this.gluon$cachedStarBrightness = val;
            return val;
        }
        if (attribute == EnvironmentAttributes.MOON_PHASE) {
            if (this.gluon$frameCacheHit && this.gluon$cachedMoonPhase != null) {
                return this.gluon$cachedMoonPhase;
            }
            Object val = original.call(probe, attribute, partialTick);
            this.gluon$cachedMoonPhase = val;
            return val;
        }
        return original.call(probe, attribute, partialTick);
    }
}
