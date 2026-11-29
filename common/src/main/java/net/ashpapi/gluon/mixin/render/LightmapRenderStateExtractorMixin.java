package net.ashpapi.gluon.mixin.render;

import java.lang.ref.WeakReference;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.ashpapi.gluon.mixin.client.ClientLevelSkyFlashAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightmapRenderStateExtractor.class, priority = 1500)
public abstract class LightmapRenderStateExtractorMixin {

    @Shadow
    private boolean needsUpdate;

    @Shadow
    private float blockLightFlicker;

    @Shadow
    @Final
    private RandomSource randomSource;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private GameRenderer renderer;

    @Unique
    private float gluon$prevFlicker = 0.0F;

    @Unique
    private int gluon$prevEpoch = -1;

    @Unique
    private double gluon$prevGamma = Double.NaN;

    @Unique
    private double gluon$prevDarknessScale = Double.NaN;

    @Unique
    private float gluon$prevWaterVision = Float.NaN;

    @Unique
    private boolean gluon$prevNightVision;

    @Unique
    private boolean gluon$prevDarkness;

    @Unique
    private boolean gluon$prevConduitPower;

    @Unique
    private float gluon$prevBossDarkening = Float.NaN;

    @Unique
    private WeakReference<ClientLevel> gluon$prevLevel = new WeakReference<>(null);

    @Unique
    private int gluon$prevSkyDarken = Integer.MIN_VALUE;

    @Unique
    private float gluon$prevAmbientLight = Float.NaN;

    @Unique
    private float gluon$prevEndFlash = 0.0F;

    @Unique
    private boolean gluon$prevSkyFlash;

    @Unique
    private float gluon$prevSkyLightFactor = Float.NaN;

    @Unique
    private float gluon$prevSkyColorR = Float.NaN;

    @Unique
    private float gluon$prevSkyColorG = Float.NaN;

    @Unique
    private float gluon$prevSkyColorB = Float.NaN;

    @Unique
    private float gluon$prevAmbientR = Float.NaN;

    @Unique
    private float gluon$prevAmbientG = Float.NaN;

    @Unique
    private float gluon$prevAmbientB = Float.NaN;

    @Unique
    private float gluon$prevBlockTintR = Float.NaN;

    @Unique
    private float gluon$prevBlockTintG = Float.NaN;

    @Unique
    private float gluon$prevBlockTintB = Float.NaN;

    @Unique
    private float gluon$prevNvColorR = Float.NaN;

    @Unique
    private float gluon$prevNvColorG = Float.NaN;

    @Unique
    private float gluon$prevNvColorB = Float.NaN;

    @Unique
    private static boolean gluon$vecChanged(Vector3fc v, float pr, float pg, float pb) {
        return Float.isNaN(pr)
                || Math.abs(v.x() - pr) > 1.0E-4F
                || Math.abs(v.y() - pg) > 1.0E-4F
                || Math.abs(v.z() - pb) > 1.0E-4F;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void gluon$differentialLightmapTick(CallbackInfo ci) {
        ci.cancel();

        float delta = (this.randomSource.nextFloat() - this.randomSource.nextFloat())
                * this.randomSource.nextFloat()
                * this.randomSource.nextFloat()
                * 0.1F;
        this.blockLightFlicker += delta;
        this.blockLightFlicker *= 0.9F;

        boolean dirty = Math.abs(this.blockLightFlicker - this.gluon$prevFlicker) > 0.015F;

        int epoch = GluonClientCaches.epoch();
        if (epoch != this.gluon$prevEpoch) {
            this.gluon$prevEpoch = epoch;
            dirty = true;
        }

        LocalPlayer player = this.minecraft.player;
        boolean hasNv = false;
        boolean hasConduit = false;
        if (player != null) {
            MobEffectInstance nv = player.getEffect(MobEffects.NIGHT_VISION);
            hasNv = nv != null;
            if (hasNv != this.gluon$prevNightVision || (hasNv && nv.endsWithin(200))) {
                this.gluon$prevNightVision = hasNv;
                dirty = true;
            }
            boolean hasDarkness = player.hasEffect(MobEffects.DARKNESS);
            if (hasDarkness || this.gluon$prevDarkness) {
                this.gluon$prevDarkness = hasDarkness;
                dirty = true;
            }
            hasConduit = player.hasEffect(MobEffects.CONDUIT_POWER);
            if (hasConduit != this.gluon$prevConduitPower) {
                this.gluon$prevConduitPower = hasConduit;
                dirty = true;
            }
            float waterVision = player.getWaterVision();
            if (waterVision != this.gluon$prevWaterVision) {
                this.gluon$prevWaterVision = waterVision;
                dirty = true;
            }
        } else {
            if (this.gluon$prevNightVision || this.gluon$prevDarkness || this.gluon$prevConduitPower || !Float.isNaN(this.gluon$prevWaterVision)) {
                this.gluon$prevNightVision = false;
                this.gluon$prevDarkness = false;
                this.gluon$prevConduitPower = false;
                this.gluon$prevWaterVision = Float.NaN;
                dirty = true;
            }
        }

        ClientLevel level = this.minecraft.level;
        if (level != this.gluon$prevLevel.get()) {
            this.gluon$prevLevel = new WeakReference<>(level);
            this.gluon$prevSkyDarken = Integer.MIN_VALUE;
            this.gluon$prevAmbientLight = Float.NaN;
            this.gluon$prevEndFlash = 0.0F;
            this.gluon$prevSkyFlash = false;
            this.gluon$prevSkyLightFactor = Float.NaN;
            this.gluon$prevSkyColorR = Float.NaN;
            this.gluon$prevSkyColorG = Float.NaN;
            this.gluon$prevSkyColorB = Float.NaN;
            this.gluon$prevAmbientR = Float.NaN;
            this.gluon$prevAmbientG = Float.NaN;
            this.gluon$prevAmbientB = Float.NaN;
            this.gluon$prevBlockTintR = Float.NaN;
            this.gluon$prevBlockTintG = Float.NaN;
            this.gluon$prevBlockTintB = Float.NaN;
            this.gluon$prevNvColorR = Float.NaN;
            this.gluon$prevNvColorG = Float.NaN;
            this.gluon$prevNvColorB = Float.NaN;
            dirty = true;
        }
        if (level != null) {
            int skyDarken = level.getSkyDarken();
            if (skyDarken != this.gluon$prevSkyDarken) {
                this.gluon$prevSkyDarken = skyDarken;
                dirty = true;
            }
            float ambientLight = level.dimensionType().ambientLight();
            if (Float.isNaN(this.gluon$prevAmbientLight) || ambientLight != this.gluon$prevAmbientLight) {
                this.gluon$prevAmbientLight = ambientLight;
                dirty = true;
            }
            boolean hideFlash = this.minecraft.options.hideLightningFlash().get();
            boolean skyFlash = !hideFlash
                    && level instanceof ClientLevelSkyFlashAccessor flashAccessor
                    && flashAccessor.gluon$getSkyFlashTime() > 0;
            if (skyFlash != this.gluon$prevSkyFlash) {
                this.gluon$prevSkyFlash = skyFlash;
                dirty = true;
            }
            EndFlashState endFlash = level.endFlashState();
            float flashIntensity = (!hideFlash && endFlash != null) ? endFlash.getIntensity(1.0F) : 0.0F;
            if (flashIntensity > 0.0F) {
                BossHealthOverlay bossOverlay = this.minecraft.gui.hud.getBossOverlay();
                if (bossOverlay != null && bossOverlay.shouldCreateWorldFog()) {
                    flashIntensity /= 3.0F;
                }
            }
            if (Math.abs(flashIntensity - this.gluon$prevEndFlash) > 1.0E-5F) {
                this.gluon$prevEndFlash = flashIntensity;
                dirty = true;
            }
        }

        float bossDarkening = this.renderer.bossOverlayWorldDarkening(1.0F);
        if (Float.isNaN(this.gluon$prevBossDarkening) || Math.abs(bossDarkening - this.gluon$prevBossDarkening) > 1.0E-4F) {
            this.gluon$prevBossDarkening = bossDarkening;
            dirty = true;
        }

        double gamma = this.minecraft.options.gamma().get();
        if (gamma != this.gluon$prevGamma) {
            this.gluon$prevGamma = gamma;
            dirty = true;
        }

        double darknessScale = this.minecraft.options.darknessEffectScale().get();
        if (darknessScale != this.gluon$prevDarknessScale) {
            this.gluon$prevDarknessScale = darknessScale;
            dirty = true;
        }

        Camera camera = this.renderer.mainCamera();
        if (camera != null) {
            EnvironmentAttributeProbe probe = camera.attributeProbe();
            if (probe != null) {
                float skyFactor = probe.getValue(EnvironmentAttributes.SKY_LIGHT_FACTOR, 1.0F);
                if (Float.isNaN(this.gluon$prevSkyLightFactor) || Math.abs(skyFactor - this.gluon$prevSkyLightFactor) > 1.0E-4F) {
                    this.gluon$prevSkyLightFactor = skyFactor;
                    dirty = true;
                }
                Vector3fc skyColor = probe.getValue(EnvironmentAttributes.SKY_LIGHT_COLOR, 1.0F);
                if (skyColor != null && gluon$vecChanged(skyColor, this.gluon$prevSkyColorR, this.gluon$prevSkyColorG, this.gluon$prevSkyColorB)) {
                    this.gluon$prevSkyColorR = skyColor.x();
                    this.gluon$prevSkyColorG = skyColor.y();
                    this.gluon$prevSkyColorB = skyColor.z();
                    dirty = true;
                }
                Vector3fc ambientColor = probe.getValue(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, 1.0F);
                if (ambientColor != null && gluon$vecChanged(ambientColor, this.gluon$prevAmbientR, this.gluon$prevAmbientG, this.gluon$prevAmbientB)) {
                    this.gluon$prevAmbientR = ambientColor.x();
                    this.gluon$prevAmbientG = ambientColor.y();
                    this.gluon$prevAmbientB = ambientColor.z();
                    dirty = true;
                }
                Vector3fc blockTint = probe.getValue(EnvironmentAttributes.BLOCK_LIGHT_TINT, 1.0F);
                if (blockTint != null && gluon$vecChanged(blockTint, this.gluon$prevBlockTintR, this.gluon$prevBlockTintG, this.gluon$prevBlockTintB)) {
                    this.gluon$prevBlockTintR = blockTint.x();
                    this.gluon$prevBlockTintG = blockTint.y();
                    this.gluon$prevBlockTintB = blockTint.z();
                    dirty = true;
                }
                if (hasNv || hasConduit) {
                    Vector3fc nvColor = probe.getValue(EnvironmentAttributes.NIGHT_VISION_COLOR, 1.0F);
                    if (nvColor != null && gluon$vecChanged(nvColor, this.gluon$prevNvColorR, this.gluon$prevNvColorG, this.gluon$prevNvColorB)) {
                        this.gluon$prevNvColorR = nvColor.x();
                        this.gluon$prevNvColorG = nvColor.y();
                        this.gluon$prevNvColorB = nvColor.z();
                        dirty = true;
                    }
                }
            }
        }

        if (dirty) {
            this.needsUpdate = true;
            this.gluon$prevFlicker = this.blockLightFlicker;
        }
    }
}
