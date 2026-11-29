package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.ref.WeakReference;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = FogRenderer.class, priority = 1500)
public abstract class FogRendererMixin {

    @Shadow
    protected abstract FogType getFogType(Camera camera);

    @Unique
    private WeakReference<ClientLevel> gluon$lastLevel = new WeakReference<>(null);

    @Unique
    private int gluon$lastEpoch = -1;

    @Unique
    private long gluon$lastGameTime = Long.MIN_VALUE;

    @Unique
    private int gluon$lastSubTick = -1;

    @Unique
    private FogType gluon$lastFogType;

    @Unique
    private int gluon$lastCamX = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastCamY = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastCamZ = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastRenderDist = Integer.MIN_VALUE;

    @Unique
    private int gluon$lastDarkenBits;

    @Unique
    private int gluon$lastRainBits;

    @Unique
    private int gluon$lastLookX;

    @Unique
    private int gluon$lastLookZ;

    @Unique
    private float gluon$cachedR;

    @Unique
    private float gluon$cachedG;

    @Unique
    private float gluon$cachedB;

    @Unique
    private float gluon$cachedA;

    @Unique
    private boolean gluon$cacheValid;

    @WrapMethod(method = "computeFogColor")
    private void gluon$cacheFogColor(
            Camera camera,
            float partialTick,
            ClientLevel level,
            int renderDistanceChunks,
            float darkenWorldAmount,
            Vector4f output,
            Operation<Void> original
    ) {
        if (level == null || camera == null || level.isThundering() || camera.isPanoramicMode()) {
            this.gluon$cacheValid = false;
            original.call(camera, partialTick, level, renderDistanceChunks, darkenWorldAmount, output);
            return;
        }
        FogType fogType = this.getFogType(camera);
        if (fogType == FogType.WATER || fogType == FogType.LAVA || fogType == FogType.POWDER_SNOW) {
            this.gluon$cacheValid = false;
            original.call(camera, partialTick, level, renderDistanceChunks, darkenWorldAmount, output);
            return;
        }
        Entity entity = camera.entity();
        if (entity instanceof LocalPlayer lp && lp.getWaterVision() > 0.0F && lp.getWaterVision() < 1.0F) {
            this.gluon$cacheValid = false;
            original.call(camera, partialTick, level, renderDistanceChunks, darkenWorldAmount, output);
            return;
        }
        if (entity instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS)
                || living.hasEffect(MobEffects.DARKNESS)
                || living.hasEffect(MobEffects.NIGHT_VISION))) {
            this.gluon$cacheValid = false;
            original.call(camera, partialTick, level, renderDistanceChunks, darkenWorldAmount, output);
            return;
        }

        int epoch = GluonClientCaches.epoch();
        long gameTime = level.getGameTime();
        int subTick = (int) (partialTick * 4.0F);
        Vec3 camPos = camera.position();
        int camX = (int) Math.floor(camPos.x * 4.0);
        int camY = (int) Math.floor(camPos.y * 4.0);
        int camZ = (int) Math.floor(camPos.z * 4.0);
        int darkenBits = Float.floatToRawIntBits(darkenWorldAmount);
        int rainBits = Float.floatToRawIntBits(level.getRainLevel(partialTick));
        Vector3fc fwd = camera.forwardVector();
        int lookX = Math.round(fwd.x() * 16.0F);
        int lookZ = Math.round(fwd.z() * 16.0F);

        if (this.gluon$cacheValid
                && this.gluon$lastEpoch == epoch
                && this.gluon$lastLevel.get() == level
                && this.gluon$lastGameTime == gameTime
                && this.gluon$lastSubTick == subTick
                && this.gluon$lastFogType == fogType
                && this.gluon$lastCamX == camX
                && this.gluon$lastCamY == camY
                && this.gluon$lastCamZ == camZ
                && this.gluon$lastRenderDist == renderDistanceChunks
                && this.gluon$lastDarkenBits == darkenBits
                && this.gluon$lastRainBits == rainBits
                && this.gluon$lastLookX == lookX
                && this.gluon$lastLookZ == lookZ) {
            output.set(this.gluon$cachedR, this.gluon$cachedG, this.gluon$cachedB, this.gluon$cachedA);
            return;
        }

        original.call(camera, partialTick, level, renderDistanceChunks, darkenWorldAmount, output);

        this.gluon$lastEpoch = epoch;
        this.gluon$lastLevel = new WeakReference<>(level);
        this.gluon$lastGameTime = gameTime;
        this.gluon$lastSubTick = subTick;
        this.gluon$lastFogType = fogType;
        this.gluon$lastCamX = camX;
        this.gluon$lastCamY = camY;
        this.gluon$lastCamZ = camZ;
        this.gluon$lastRenderDist = renderDistanceChunks;
        this.gluon$lastDarkenBits = darkenBits;
        this.gluon$lastRainBits = rainBits;
        this.gluon$lastLookX = lookX;
        this.gluon$lastLookZ = lookZ;
        this.gluon$cachedR = output.x;
        this.gluon$cachedG = output.y;
        this.gluon$cachedB = output.z;
        this.gluon$cachedA = output.w;
        this.gluon$cacheValid = true;
    }
}
