package net.ashpapi.gluon.neoforge.client.platform;

import com.mojang.blaze3d.platform.Transparency;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.ashpapi.gluon.client.platform.GluonClientHooks;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel;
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
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.extensions.BlockStateModelExtension;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class NeoForgeClientHooks implements GluonClientHooks {

    private static final int MAX_META_ENTRIES = 65536;

    private static final ConcurrentHashMap<BakedNormals, BakedNormals> NORMALS_POOL = new ConcurrentHashMap<>(256);
    private static final ConcurrentHashMap<BakedColors, BakedColors> COLORS_POOL = new ConcurrentHashMap<>(256);

    private static final @Nullable Field DELEGATE_FIELD;

    static {
        Field del = null;
        try {
            del = DelegateBlockStateModel.class.getDeclaredField("delegate");
            del.setAccessible(true);
        } catch (Throwable ignored) {
        }
        DELEGATE_FIELD = del;
    }

    private static final ClassValue<Boolean> DYNAMIC_MODEL_CLASS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> cls) {
            if (cls == SingleVariant.class || cls == WeightedVariants.class || cls == MultiPartModel.class) {
                return Boolean.FALSE;
            }
            try {
                Class<?> declaring = cls.getMethod(
                        "collectParts",
                        BlockAndTintGetter.class,
                        BlockPos.class,
                        BlockState.class,
                        RandomSource.class,
                        List.class
                ).getDeclaringClass();
                if (declaring == BlockStateModelExtension.class
                        || declaring == DynamicBlockStateModel.class
                        || declaring == DelegateBlockStateModel.class) {
                    return Boolean.FALSE;
                }
                return Boolean.TRUE;
            } catch (Throwable ignored) {
                return Boolean.TRUE;
            }
        }
    };

    @Override
    public void onBuildMapDecorationState(MapRenderState.MapDecorationRenderState state, MapDecoration decoration) {
        state.type = decoration.type();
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
        BakedNormals normals = internNormals(quad.bakedNormals());
        BakedColors colors = internColors(quad.bakedColors());
        if (p0 == quad.position0()
                && p1 == quad.position1()
                && p2 == quad.position2()
                && p3 == quad.position3()
                && mat == quad.materialInfo()
                && normals == quad.bakedNormals()
                && colors == quad.bakedColors()) {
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
                mat,
                normals,
                colors
        );
    }

    @Override
    public void clearExtraQuadPools() {
        NORMALS_POOL.clear();
        COLORS_POOL.clear();
    }

    @Override
    public @Nullable BlockStateModel unwrapStaticBlockModel(BlockStateModel model) {
        if (model == null || DYNAMIC_MODEL_CLASS.get(model.getClass())) {
            return null;
        }
        if (model instanceof DelegateBlockStateModel && DELEGATE_FIELD != null) {
            try {
                return (BlockStateModel) DELEGATE_FIELD.get(model);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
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
        BakedQuad.MaterialInfo matInfo = BakedQuad.MaterialInfo.of(
                material,
                transparency,
                tintIndex,
                null,
                0,
                ambientOcclusion
        );
        BakedNormals bakedNormals = BakedNormals.of(BakedNormals.pack(normal));
        return new BakedQuad(
                q0,
                q1,
                q2,
                q3,
                uv0,
                uv1,
                uv2,
                uv3,
                dir,
                matInfo,
                bakedNormals,
                BakedColors.DEFAULT
        );
    }

    @Override
    public void resetExtraEntityRenderState(EntityRenderState state) {
        state.resetRenderData();
        state.partialTick = 0.0F;
    }

    @Override
    public float getZeroScaleFovModifier(Player player, float currentModifier) {
        return ClientHooks.getFieldOfViewModifier(player, currentModifier, 0.0F);
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable AABB getBlockEntityRenderBoundingBox(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity) {
        BlockEntityRenderer<BlockEntity, ?> rawRenderer = (BlockEntityRenderer<BlockEntity, ?>) renderer;
        AABB box = rawRenderer.getRenderBoundingBox(blockEntity);
        if (box == null || box.isInfinite() || box.hasNaN()) {
            return null;
        }
        return box;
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
        state.partialTick = partialTick;
        RenderNameTagEvent.CanRender event = new RenderNameTagEvent.CanRender(
                entity,
                state,
                rawName,
                noopRenderer,
                partialTick
        );
        NeoForge.EVENT_BUS.post(event);
        TriState canRender = event.canRender();
        boolean showName = canRender.isTrue() || (canRender.isDefault() && defaultShouldShow);
        if (showName) {
            state.nameTag = event.getContent();
        }
        return showName;
    }

    private static BakedNormals internNormals(BakedNormals normals) {
        if (normals == null) {
            return null;
        }
        BakedNormals existing = NORMALS_POOL.get(normals);
        if (existing != null) {
            return existing;
        }
        if (NORMALS_POOL.size() < MAX_META_ENTRIES) {
            BakedNormals raced = NORMALS_POOL.putIfAbsent(normals, normals);
            return raced != null ? raced : normals;
        }
        return normals;
    }

    private static BakedColors internColors(BakedColors colors) {
        if (colors == null) {
            return null;
        }
        BakedColors existing = COLORS_POOL.get(colors);
        if (existing != null) {
            return existing;
        }
        if (COLORS_POOL.size() < MAX_META_ENTRIES) {
            BakedColors raced = COLORS_POOL.putIfAbsent(colors, colors);
            return raced != null ? raced : colors;
        }
        return colors;
    }
}
