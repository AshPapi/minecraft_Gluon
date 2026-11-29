package net.ashpapi.gluon.client.platform;

import com.mojang.blaze3d.platform.Transparency;
import java.util.ServiceLoader;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public interface GluonClientHooks {

    GluonClientHooks INSTANCE = ServiceLoader.load(GluonClientHooks.class, GluonClientHooks.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No GluonClientHooks implementation found"));

    void onBuildMapDecorationState(MapRenderState.MapDecorationRenderState state, MapDecoration decoration);

    BakedQuad rebuildCanonicalQuad(
            BakedQuad quad,
            Vector3fc p0,
            Vector3fc p1,
            Vector3fc p2,
            Vector3fc p3,
            BakedQuad.MaterialInfo mat
    );

    void clearExtraQuadPools();

    @Nullable BlockStateModel unwrapStaticBlockModel(BlockStateModel model);

    BakedQuad createBakedQuad(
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
    );

    void resetExtraEntityRenderState(EntityRenderState state);

    float getZeroScaleFovModifier(Player player, float currentModifier);

    @Nullable AABB getBlockEntityRenderBoundingBox(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity);

    boolean evaluateOccludedNameTag(
            Entity entity,
            EntityRenderState state,
            @Nullable Component rawName,
            EntityRenderer<?, ?> noopRenderer,
            float partialTick,
            boolean defaultShouldShow
    );
}
