package net.ashpapi.gluon.fabric.client.platform;

import com.mojang.blaze3d.platform.Transparency;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Predicate;
import net.ashpapi.gluon.client.platform.GluonClientHooks;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class FabricClientHooks implements GluonClientHooks {

    private static final @Nullable Field WRAPPED_MODEL_FIELD = resolveWrappedField();

    private static final ClassValue<Boolean> PURE_STATIC_WRAPPER = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> cls) {
            if (!WrapperBlockStateModel.class.isAssignableFrom(cls)) {
                return Boolean.FALSE;
            }
            try {
                Method collectParts = cls.getMethod("collectParts", RandomSource.class, List.class);
                if (collectParts.getDeclaringClass() != WrapperBlockStateModel.class) {
                    return Boolean.FALSE;
                }
                Method emitQuads = cls.getMethod(
                        "emitQuads",
                        QuadEmitter.class,
                        BlockAndTintGetter.class,
                        BlockPos.class,
                        BlockState.class,
                        RandomSource.class,
                        Predicate.class
                );
                return emitQuads.getDeclaringClass() == WrapperBlockStateModel.class;
            } catch (Throwable ignored) {
                return Boolean.FALSE;
            }
        }
    };

    private static @Nullable Field resolveWrappedField() {
        try {
            Field f = WrapperBlockStateModel.class.getDeclaredField("wrapped");
            f.setAccessible(true);
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public void onBuildMapDecorationState(MapRenderState.MapDecorationRenderState state, MapDecoration decoration) {
    }

    @Override
    public BakedQuad rebuildCanonicalQuad(
            BakedQuad quad,
            Vector3fc p0,
            Vector3fc p1,
            Vector3fc p2,
            Vector3fc p3,
            BakedQuad.MaterialInfo mat
    ) {
        if (p0 == quad.position0()
                && p1 == quad.position1()
                && p2 == quad.position2()
                && p3 == quad.position3()
                && mat == quad.materialInfo()) {
            return quad;
        }
        return new BakedQuad(
                p0,
                p1,
                p2,
                p3,
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
                quad.direction(),
                mat
        );
    }

    @Override
    public void clearExtraQuadPools() {
    }

    @Override
    public @Nullable BlockStateModel unwrapStaticBlockModel(BlockStateModel model) {
        if (!(model instanceof WrapperBlockStateModel) || WRAPPED_MODEL_FIELD == null) {
            return null;
        }
        if (!PURE_STATIC_WRAPPER.get(model.getClass())) {
            return null;
        }
        try {
            return (BlockStateModel) WRAPPED_MODEL_FIELD.get(model);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public BakedQuad createBakedQuad(
            Vector3fc q0,
            Vector3fc q1,
            Vector3fc q2,
            Vector3fc q3,
            long uv0,
            long uv1,
            long uv2,
            long uv3,
            Direction dir,
            Vector3fc normal,
            Material.Baked material,
            Transparency transparency,
            int tintIndex,
            boolean ambientOcclusion
    ) {
        BakedQuad.MaterialInfo matInfo = BakedQuad.MaterialInfo.of(material, transparency, tintIndex, null, 0);
        return new BakedQuad(q0, q1, q2, q3, uv0, uv1, uv2, uv3, dir, matInfo);
    }

    @Override
    public void resetExtraEntityRenderState(EntityRenderState state) {
        if (state instanceof FabricRenderState fabricState) {
            fabricState.clearExtraData();
        }
    }

    @Override
    public float getZeroScaleFovModifier(Player player, float currentModifier) {
        return currentModifier;
    }

    @Override
    public @Nullable AABB getBlockEntityRenderBoundingBox(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity) {
        return null;
    }

    @Override
    public boolean evaluateOccludedNameTag(
            Entity entity,
            EntityRenderState state,
            @Nullable Component rawName,
            EntityRenderer<?, ?> noopRenderer,
            float partialTick,
            boolean defaultShouldShow
    ) {
        if (defaultShouldShow) {
            state.nameTag = rawName;
            return true;
        }
        return false;
    }
}
