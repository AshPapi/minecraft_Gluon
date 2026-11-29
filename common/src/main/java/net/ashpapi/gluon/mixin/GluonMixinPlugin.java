package net.ashpapi.gluon.mixin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.ashpapi.gluon.config.GluonConfig;
import net.ashpapi.gluon.platform.GluonPlatform;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class GluonMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("Gluon/MixinPlugin");

    private static final Set<String> APPLIED_MIXINS = ConcurrentHashMap.newKeySet();
    private static final Set<String> SKIPPED_MIXINS = ConcurrentHashMap.newKeySet();
    private static final CopyOnWriteArrayList<String> DISABLE_REASONS = new CopyOnWriteArrayList<>();

    private static final Set<String> SHARED_DISABLED_MIXINS = ConcurrentHashMap.newKeySet();
    private static volatile boolean sharedDisableLightingPackage;
    private static volatile boolean initialized;

    private String mixinPrefix = "";

    public static int getActiveMixinCount() {
        return APPLIED_MIXINS.size();
    }

    public static int getDisabledMixinCount() {
        return SKIPPED_MIXINS.size();
    }

    public static List<String> getDisableReasons() {
        return Collections.unmodifiableList(DISABLE_REASONS);
    }

    public static boolean recordMixinDecision(String mixinClassName, boolean apply) {
        if (apply) {
            APPLIED_MIXINS.add(mixinClassName);
            SKIPPED_MIXINS.remove(mixinClassName);
        } else {
            SKIPPED_MIXINS.add(mixinClassName);
            APPLIED_MIXINS.remove(mixinClassName);
        }
        return apply;
    }

    public static void addDisableReason(String reason) {
        if (reason != null && !reason.isEmpty()) {
            DISABLE_REASONS.addIfAbsent(reason);
        }
    }

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPrefix = (mixinPackage != null && !mixinPackage.isEmpty()) ? mixinPackage + "." : "";
        ensureInitializedOnce();
    }

    private static void ensureInitializedOnce() {
        if (initialized) {
            return;
        }
        synchronized (GluonMixinPlugin.class) {
            if (initialized) {
                return;
            }
            initializeRules();
            initialized = true;
        }
    }

    private static void initializeRules() {
        GluonConfig.ensureLoaded();

        Set<String> reasons = new LinkedHashSet<>();

        boolean hasSodium = hasAny("sodium", "embeddium", "rubidium");
        boolean hasImmediatelyFast = hasAny("immediatelyfast");
        boolean hasShaders = hasAny("iris", "oculus");
        boolean hasVitrail = hasAny("vitrail", "vulkanmod");
        boolean hasVitrailMod = hasAny("vitrail");
        boolean hasEbe = hasAny("enhancedblockentities", "ebe_reloaded", "ebe");
        boolean hasMoonrise = hasAny("moonrise");
        boolean hasLighting = hasMoonrise || hasAny("scalablelux", "starlight");
        boolean hasC2me = hasAny("c2me", "c2me_base", "c2me-base");
        boolean hasSoundPhysics = hasAny("sound_physics_remastered");
        boolean hasSkinLayers = hasAny("skinlayers3d");
        boolean hasPapirius = hasAny("papirius", "voxy");

        boolean cfgEbe = GluonConfig.ebe();
        boolean cfgEbeSodium = GluonConfig.ebeSodiumAdapter();
        boolean cfgEbeVitrail = GluonConfig.ebeVitrailAdapter();
        boolean hasCustomRenderer = !hasSodium && hasCustomBlockRenderer();

        boolean allowVanillaEbe = cfgEbe && !hasSodium && !hasVitrail && !hasEbe && !hasShaders && !hasCustomRenderer;
        boolean allowSodiumEbe = cfgEbe && cfgEbeSodium && hasSodium && !hasVitrail && !hasEbe && !hasShaders;
        boolean allowVitrailEbe = cfgEbe && cfgEbeSodium && cfgEbeVitrail && hasSodium && hasVitrailMod && !hasEbe && !hasShaders;

        if (cfgEbe && hasCustomRenderer && !hasVitrail && !hasEbe && !hasShaders) {
            reasons.add("mod:frapi_renderer");
        }

        if (!allowVanillaEbe) {
            SHARED_DISABLED_MIXINS.add("render.SectionCompilerEbeMixin");
            SHARED_DISABLED_MIXINS.add("render.SectionCompilerResultsEbeMixin");
            SHARED_DISABLED_MIXINS.add("render.CompiledSectionMeshEbeMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderSectionEbeCommitMixin");
        }
        if (!allowSodiumEbe) {
            SHARED_DISABLED_MIXINS.add("render.SodiumEbeMixin");
        }
        if (!allowVitrailEbe) {
            SHARED_DISABLED_MIXINS.add("render.VitrailEbeMixin");
        }
        if (!allowSodiumEbe && !allowVitrailEbe) {
            SHARED_DISABLED_MIXINS.add("render.SodiumEbeCommitMixin");
        }
        if (!allowVanillaEbe && !allowSodiumEbe && !allowVitrailEbe) {
            disableEbeRuntimeMixins();
        }
        if (!hasVitrail) {
            SHARED_DISABLED_MIXINS.add("render.VitrailShadowPassMixin");
        }
        if (!hasSodium && !hasVitrail) {
            SHARED_DISABLED_MIXINS.add("render.SodiumBlockOcclusionMixin");
        }
        if (!hasShaders && !hasVitrail) {
            SHARED_DISABLED_MIXINS.add("weather.WeatherPrecipitationCullingMixin");
        }

        if (hasSodium) {
            reasons.add("mod:sodium");
            SHARED_DISABLED_MIXINS.add("client.VertexConsumer3DFastMixin");
            SHARED_DISABLED_MIXINS.add("client.VertexConsumerFastMixin");
            SHARED_DISABLED_MIXINS.add("particle.QuadParticleRenderStateMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartCubeMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelMixin");
            SHARED_DISABLED_MIXINS.add("render.CloudRendererMixin");
            SHARED_DISABLED_MIXINS.add("biome.ClientLevelBiomeBlendMixin");
            SHARED_DISABLED_MIXINS.add("biome.FastBlockTintCacheMixin");
        }
        if (hasImmediatelyFast) {
            reasons.add("mod:immediatelyfast");
            disableGuiBatchingGroup();
            SHARED_DISABLED_MIXINS.add("client.VertexConsumer3DFastMixin");
            SHARED_DISABLED_MIXINS.add("client.VertexConsumerFastMixin");
            SHARED_DISABLED_MIXINS.add("client.ByteBufferBuilderMixin");
            SHARED_DISABLED_MIXINS.add("client.FontSplitterFastMixin");
            SHARED_DISABLED_MIXINS.add("client.FontManagerCacheMixin");
            SHARED_DISABLED_MIXINS.add("client.FontTextureAtlasMixin");
            SHARED_DISABLED_MIXINS.add("client.UnihexProviderFastMixin");
            SHARED_DISABLED_MIXINS.add("map.MapRendererMixin");
            SHARED_DISABLED_MIXINS.add("map.MapInstanceTextureMixin");
            SHARED_DISABLED_MIXINS.add("map.MapRenderStateMixin");
            SHARED_DISABLED_MIXINS.add("map.MapTextureManagerMixin");
            SHARED_DISABLED_MIXINS.add("map.MapGuiGraphicsMixin");
            SHARED_DISABLED_MIXINS.add("particle.QuadParticleRenderStateMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartCubeMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypesTextSortMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderSetupBuilderTextSortMixin");
        }
        if (hasShaders) {
            reasons.add("mod:shaders");
            SHARED_DISABLED_MIXINS.add("render.LightmapRenderStateExtractorMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartCubeMixin");
            SHARED_DISABLED_MIXINS.add("render.LivingEntityRendererLodMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererGroupMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererStateMixin");
            SHARED_DISABLED_MIXINS.add("render.TextFeatureRendererBatchMixin");
            SHARED_DISABLED_MIXINS.add("render.TextGlyphRendererFastMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypesTextSortMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderSetupBuilderTextSortMixin");
            SHARED_DISABLED_MIXINS.add("render.CloudRendererMixin");
            SHARED_DISABLED_MIXINS.add("render.FogRendererMixin");
            SHARED_DISABLED_MIXINS.add("render.SkyRendererMixin");
            SHARED_DISABLED_MIXINS.add("weather.WeatherEffectRendererMixin");
            SHARED_DISABLED_MIXINS.add("client.CameraMixin");
        }
        if (hasVitrail) {
            reasons.add("mod:vitrail");
            SHARED_DISABLED_MIXINS.add("client.VertexConsumer3DFastMixin");
            SHARED_DISABLED_MIXINS.add("client.VertexConsumerFastMixin");
            SHARED_DISABLED_MIXINS.add("client.ByteBufferBuilderMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartCubeMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelMixin");
            SHARED_DISABLED_MIXINS.add("render.LightmapRenderStateExtractorMixin");
            SHARED_DISABLED_MIXINS.add("render.LivingEntityRendererLodMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererGroupMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererStateMixin");
            SHARED_DISABLED_MIXINS.add("render.TextFeatureRendererBatchMixin");
            SHARED_DISABLED_MIXINS.add("render.TextGlyphRendererFastMixin");
            SHARED_DISABLED_MIXINS.add("render.CloudRendererMixin");
            SHARED_DISABLED_MIXINS.add("render.FogRendererMixin");
            SHARED_DISABLED_MIXINS.add("render.SkyRendererMixin");
            SHARED_DISABLED_MIXINS.add("weather.ClientLevelWeatherMixin");
            SHARED_DISABLED_MIXINS.add("weather.WeatherEffectRendererMixin");
            SHARED_DISABLED_MIXINS.add("client.CameraMixin");
        }
        if (hasPapirius) {
            reasons.add("mod:papirius/voxy");
            SHARED_DISABLED_MIXINS.add("render.FogRendererMixin");
            SHARED_DISABLED_MIXINS.add("render.SkyRendererMixin");
        }
        if (hasSkinLayers) {
            reasons.add("mod:skinlayers3d");
            SHARED_DISABLED_MIXINS.add("render.ModelPartMixin");
            SHARED_DISABLED_MIXINS.add("render.ModelPartCubeMixin");
        }
        if (hasSoundPhysics) {
            reasons.add("mod:sound_physics_remastered");
            SHARED_DISABLED_MIXINS.add("sound.SoundEngineMixin");
        }

        boolean hasEntityCulling = hasAny("entityculling");
        boolean hasParticleCore = hasAny("particle_core");
        boolean hasAsyncParticles = hasAny("asyncparticles");
        boolean hasMoreCulling = hasAny("moreculling");
        boolean hasBadOptimizations = hasAny("badoptimizations");

        List<String> redundant = new ArrayList<>();
        if (hasLighting) {
            redundant.add("lighting");
            reasons.add("mod:lighting");
            sharedDisableLightingPackage = true;
        }
        if (hasMoonrise) {
            redundant.add("moonrise");
            reasons.add("mod:moonrise");
            disableMoonriseGroup();
        }
        if (hasC2me) {
            redundant.add("c2me");
            reasons.add("mod:c2me");
            disableC2meGroup();
        }

        if (true) {
            if (hasAny("lithium", "radium", "canary")) {
                redundant.add("lithium");
                reasons.add("mod:lithium");
                disableLithiumGroup();
            }
            if (hasAny("alternate-current", "alternate_current")) {
                redundant.add("alternate-current");
                reasons.add("mod:alternate-current");
                SHARED_DISABLED_MIXINS.add("redstone.DefaultRedstoneWireEvaluatorMixin");
                SHARED_DISABLED_MIXINS.add("redstone.ServerLevelRedstoneMixin");
            }
            if (hasAny("ferritecore")) {
                redundant.add("ferritecore");
                reasons.add("mod:ferritecore");
                disableFerriteCoreGroup();
            }
            if (hasAny("lazydfu")) {
                redundant.add("lazydfu");
                reasons.add("mod:lazydfu");
                SHARED_DISABLED_MIXINS.add("startup.DataFixersMixin");
                SHARED_DISABLED_MIXINS.add("startup.DataFixerUpperMixin");
                SHARED_DISABLED_MIXINS.add("startup.DataFixTypesMixin");
            }
            if (hasAny("fastmapcodec", "fast_map_codec")) {
                redundant.add("fastmapcodec");
                reasons.add("mod:fastmapcodec");
                SHARED_DISABLED_MIXINS.add("startup.BaseMapCodecMixin");
                SHARED_DISABLED_MIXINS.add("startup.StrictUnboundedMapCodecMixin");
            }
            if (hasAny("modernfix")) {
                redundant.add("modernfix");
                reasons.add("mod:modernfix");
                disableModernFixGroup();
            }
            if (hasEntityCulling) {
                redundant.add("entityculling");
                reasons.add("mod:entityculling");
                disableEntityCullingGroup();
            }
            if (hasParticleCore) {
                redundant.add("particle_core");
                reasons.add("mod:particle_core");
                SHARED_DISABLED_MIXINS.add("particle.ParticleCullingMixin");
                SHARED_DISABLED_MIXINS.add("particle.ParticleEngineMixin");
                SHARED_DISABLED_MIXINS.add("particle.QuadParticleGroupCullingMixin");
                SHARED_DISABLED_MIXINS.add("particle.SingleQuadParticleMixin");
                SHARED_DISABLED_MIXINS.add("particle.QuadParticleRenderStateMixin");
                SHARED_DISABLED_MIXINS.add("client.ClientLevelParticleSpawnMixin");
            }
            if (hasAsyncParticles) {
                redundant.add("asyncparticles");
                reasons.add("mod:asyncparticles");
                SHARED_DISABLED_MIXINS.add("particle.ParticleCullingMixin");
                SHARED_DISABLED_MIXINS.add("particle.ParticleEngineMixin");
                SHARED_DISABLED_MIXINS.add("particle.QuadParticleGroupCullingMixin");
                SHARED_DISABLED_MIXINS.add("particle.SingleQuadParticleMixin");
                SHARED_DISABLED_MIXINS.add("particle.QuadParticleRenderStateMixin");
                SHARED_DISABLED_MIXINS.add("client.ClientLevelParticleSpawnMixin");
            }
            if (hasMoreCulling) {
                redundant.add("moreculling");
                reasons.add("mod:moreculling");
                disableMoreCullingGroup();
            }
            if (hasEbe) {
                redundant.add("enhancedblockentities");
                reasons.add("mod:enhancedblockentities");
                disableEbeGroup();
                SHARED_DISABLED_MIXINS.add("blockentity.ShulkerBoxSleepMixin");
            }
            if (hasAny("krypton", "kreno", "krypton_fnp", "kryptonfoxified", "krypton_foxified", "pluto")) {
                redundant.add("krypton");
                reasons.add("mod:krypton");
                disableKryptonGroup();
            }
            if (hasAny("e4mc", "e4mc_minecraft")) {
                reasons.add("mod:e4mc");
                SHARED_DISABLED_MIXINS.add("network.CipherDecoderMixin");
                SHARED_DISABLED_MIXINS.add("network.CipherEncoderMixin");
            }
            if (hasAny("polymorph")) {
                reasons.add("mod:polymorph");
                SHARED_DISABLED_MIXINS.add("crafting.RecipeManagerFastMixin");
                SHARED_DISABLED_MIXINS.add("crafting.CraftingMenuCacheMixin");
            }
            if (hasAny("fastsuite")) {
                redundant.add("fastsuite");
                reasons.add("mod:fastsuite");
                SHARED_DISABLED_MIXINS.add("crafting.RecipeManagerFastMixin");
                SHARED_DISABLED_MIXINS.add("crafting.RecipeMapMixin");
        SHARED_DISABLED_MIXINS.add("crafting.NeoForgeRecipeMapMixin");
            }
            if (hasAny("fastbench", "fastworkbench")) {
                redundant.add("fastworkbench");
                reasons.add("mod:fastworkbench");
                disableFastWorkbenchGroup();
            }
            if (hasAny("fastfurnace")) {
                redundant.add("fastfurnace");
                reasons.add("mod:fastfurnace");
                disableFastFurnaceMixins();
            }
            if (hasAny("clumps")) {
                redundant.add("clumps");
                reasons.add("mod:clumps");
                SHARED_DISABLED_MIXINS.add("entity.ExperienceOrbFastMixin");
            }
            if (hasAny("servercore")) {
                redundant.add("servercore");
                reasons.add("mod:servercore");
                disableServerCoreGroup();
            }
            if (hasAny("noisium", "noisiumed")) {
                redundant.add("noisium");
                reasons.add("mod:noisium");
                disableNoisiumGroup();
            }
            if (hasBadOptimizations) {
                redundant.add("badoptimizations");
                reasons.add("mod:badoptimizations");
                disableBadOptimizationsModOverlap();
            }
            if (hasAny("fastmap")) {
                redundant.add("fastmap");
                reasons.add("mod:fastmap");
                disableFastMapGroup();
            }
            if (hasAny("smoothmaps")) {
                reasons.add("mod:smoothmaps");
                SHARED_DISABLED_MIXINS.add("render.PaintingRendererMixin");
                SHARED_DISABLED_MIXINS.add("render.PaintingRenderStateMixin");
            }
            applyBadOptimizationsModProperties(reasons);
        }

        boolean cfgEntityCulling = GluonConfig.entityCulling();
        boolean cfgParticleCulling = GluonConfig.particleCulling();
        boolean cfgClientTickCulling = GluonConfig.clientTickCulling();
        boolean cfgMoreCulling = GluonConfig.moreCulling();
        boolean cfgBadOptimizations = GluonConfig.badOptimizations();

        boolean activeEntityCulling = cfgEntityCulling && !hasEntityCulling;
        boolean activeParticleCulling = cfgParticleCulling && !hasAsyncParticles && !hasParticleCore;
        boolean activeMoreCulling = cfgMoreCulling && !hasMoreCulling;
        boolean activeBadOptimizations = cfgBadOptimizations && !hasBadOptimizations;

        if (!cfgEntityCulling) {
            reasons.add("config:entityCulling");
            disableEntityCullingGroup();
        } else if (!cfgClientTickCulling) {
            reasons.add("config:clientTickCulling");
            SHARED_DISABLED_MIXINS.add("client.ClientLevelTickCullingMixin");
            SHARED_DISABLED_MIXINS.add("client.ClientLivingEntityTickMixin");
        }
        if (!cfgParticleCulling) {
            reasons.add("config:particleCulling");
            SHARED_DISABLED_MIXINS.add("particle.ParticleCullingMixin");
            SHARED_DISABLED_MIXINS.add("particle.QuadParticleGroupCullingMixin");
            SHARED_DISABLED_MIXINS.add("particle.SingleQuadParticleMixin");
            SHARED_DISABLED_MIXINS.add("particle.QuadParticleRenderStateMixin");
            SHARED_DISABLED_MIXINS.add("client.ClientLevelParticleSpawnMixin");
            SHARED_DISABLED_MIXINS.add("client.CampfireBlockEntityClientMixin");
        }
        if (!activeParticleCulling) {
            SHARED_DISABLED_MIXINS.add("particle.ParticleEngineMixin");
        }
        if (!activeEntityCulling && !activeBadOptimizations) {
            SHARED_DISABLED_MIXINS.add("render.EntityTypeMixin");
            SHARED_DISABLED_MIXINS.add("render.BlockEntityTypeMixin");
        }
        if (!activeEntityCulling && !activeParticleCulling) {
            SHARED_DISABLED_MIXINS.add("client.ClientChunkCacheOcclusionMixin");
            SHARED_DISABLED_MIXINS.add("client.ClientLevelOcclusionInvalidationMixin");
            SHARED_DISABLED_MIXINS.add("client.LevelChunkSectionOcclusionMixin");
        }
        if (!activeEntityCulling && !activeParticleCulling && !activeMoreCulling) {
            SHARED_DISABLED_MIXINS.add("client.LevelExtractorOcclusionMixin");
            SHARED_DISABLED_MIXINS.add("render.VitrailShadowPassMixin");
        }
        if (!cfgEbe) {
            reasons.add("config:ebe");
            disableEbeGroup();
        } else {
            if (!cfgEbeSodium) {
                reasons.add("config:ebeSodiumAdapter");
            }
            if (!cfgEbeVitrail) {
                reasons.add("config:ebeVitrailAdapter");
            }
        }
        if (!cfgMoreCulling) {
            reasons.add("config:moreCulling");
            disableMoreCullingGroup();
        }
        if (!activeMoreCulling && SHARED_DISABLED_MIXINS.contains("render.BlockEntityRenderDispatcherEbeMixin")) {
            SHARED_DISABLED_MIXINS.add("render.SignTextEmptyCacheMixin");
        }
        if (!GluonConfig.guiBatching()) {
            reasons.add("config:guiBatching");
            disableGuiBatchingGroup();
        }
        if (!GluonConfig.fontAtlasResizing()) {
            reasons.add("config:fontAtlasResizing");
            SHARED_DISABLED_MIXINS.add("client.FontTextureAtlasMixin");
        }
        if (!GluonConfig.mapAtlas()) {
            reasons.add("config:mapAtlas");
            SHARED_DISABLED_MIXINS.add("map.MapTextureManagerMixin");
            SHARED_DISABLED_MIXINS.add("map.MapGuiGraphicsMixin");
        }
        if (!GluonConfig.skipTextTranslucencySorting()) {
            reasons.add("config:skipTextTranslucencySorting");
            SHARED_DISABLED_MIXINS.add("render.RenderTypesTextSortMixin");
            SHARED_DISABLED_MIXINS.add("render.RenderSetupBuilderTextSortMixin");
        }
        if (!cfgBadOptimizations) {
            reasons.add("config:badOptimizations");
            disableBadOptimizationsGroup();
        }
        if (!GluonConfig.alternateCurrent()) {
            reasons.add("config:alternateCurrent");
            SHARED_DISABLED_MIXINS.add("redstone.DefaultRedstoneWireEvaluatorMixin");
            SHARED_DISABLED_MIXINS.add("redstone.ServerLevelRedstoneMixin");
        }
        if (!GluonConfig.lithiumDeep()) {
            reasons.add("config:lithiumDeep");
            disableLithiumGroup();
        }
        if (!GluonConfig.noisiumC2me()) {
            reasons.add("config:noisiumC2me");
            disableNoisiumGroup();
            disableC2meGroup();
        }
        if (!GluonConfig.fastFurnace()) {
            reasons.add("config:fastFurnace");
            disableFastFurnaceMixins();
        }
        if (!GluonConfig.fastWorkbench()) {
            reasons.add("config:fastWorkbench");
            disableFastWorkbenchGroup();
        }
        if (!GluonConfig.clumps()) {
            reasons.add("config:clumps");
            SHARED_DISABLED_MIXINS.add("entity.ExperienceOrbFastMixin");
        }
        if (!GluonConfig.serverCoreMspt()) {
            reasons.add("config:serverCoreMspt");
            disableServerCoreGroup();
        }
        if (!GluonConfig.ferriteCore()) {
            reasons.add("config:ferriteCore");
            disableFerriteCoreGroup();
        }
        if (!GluonConfig.modernFix()) {
            reasons.add("config:modernFix");
            disableModernFixGroup();
        }
        if (!GluonConfig.krypton()) {
            reasons.add("config:krypton");
            disableKryptonGroup();
        }
        if (!GluonConfig.fastMap()) {
            reasons.add("config:fastMap");
            disableFastMapGroup();
        }

        DISABLE_REASONS.addAll(reasons);

        if (!redundant.isEmpty()) {
            LOGGER.info(
                    "Detected redundant optimization mod(s) {}; Gluon yielded overlapping mixins safely (these mods are unnecessary alongside Gluon).",
                    redundant
            );
        }
    }

    private static void applyBadOptimizationsModProperties(Set<String> reasons) {
        try {
            Set<String> disabledKeys = GluonPlatform.INSTANCE.getDisabledBadOptimizationsKeys();
            if (disabledKeys.contains("lightmap")
                    || disabledKeys.contains("sky_color")
                    || disabledKeys.contains("enable_lightmap_caching")
                    || disabledKeys.contains("enable_sky_color_caching")) {
                reasons.add("modprop:badoptimizations.lightmap");
                SHARED_DISABLED_MIXINS.add("render.LightmapRenderStateExtractorMixin");
            }
            if (disabledKeys.contains("entity_renderer")
                    || disabledKeys.contains("enable_entity_renderer_caching")) {
                reasons.add("modprop:badoptimizations.entity_renderer");
                SHARED_DISABLED_MIXINS.add("render.EntityRenderDispatcherCacheMixin");
            }
            if (disabledKeys.contains("block_entity_renderer")
                    || disabledKeys.contains("enable_block_entity_renderer_caching")) {
                reasons.add("modprop:badoptimizations.block_entity_renderer");
                SHARED_DISABLED_MIXINS.add("render.BlockEntityRenderDispatcherCacheMixin");
            }
        } catch (Throwable ignored) {
        }
    }

    private static void disableFastFurnaceMixins() {
        SHARED_DISABLED_MIXINS.add("blockentity.FastFurnaceSleepMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.NeoForgeFastFurnaceSleepMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FabricFastFurnaceSleepMixin");
    }

    private static void disableEntityCullingGroup() {
        SHARED_DISABLED_MIXINS.add("render.EntityRenderDispatcherMixin");
        SHARED_DISABLED_MIXINS.add("render.EntityRendererCullingBoxMixin");
        SHARED_DISABLED_MIXINS.add("render.NeoForgeBlockEntityRenderDispatcherMixin");
        SHARED_DISABLED_MIXINS.add("render.FabricBlockEntityRenderDispatcherMixin");
        SHARED_DISABLED_MIXINS.add("render.LivingEntityRendererLodMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientLevelTickCullingMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientLivingEntityTickMixin");
    }

    private static void disableEbeRuntimeMixins() {
        SHARED_DISABLED_MIXINS.add("blockentity.StaticLidBlockEntityMixin");
        SHARED_DISABLED_MIXINS.add("client.BannerEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.BellEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.BlockColorsEbeMixin");
        SHARED_DISABLED_MIXINS.add("client.ChestEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.DecoratedPotEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.EnderChestEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.ShulkerBoxEbeClientMixin");
        SHARED_DISABLED_MIXINS.add("client.SpriteSourceListEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockEntityRenderDispatcherEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.NeoForgeBlockEntityRenderDispatcherEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.FabricBlockEntityRenderDispatcherEbeMixin");
    }

    private static void disableEbeGroup() {
        disableEbeRuntimeMixins();
        SHARED_DISABLED_MIXINS.add("render.StaticBlockEntityRenderMixin");
        SHARED_DISABLED_MIXINS.add("render.SectionCompilerEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.SectionCompilerResultsEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.CompiledSectionMeshEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.RenderSectionEbeCommitMixin");
        SHARED_DISABLED_MIXINS.add("render.SodiumEbeMixin");
        SHARED_DISABLED_MIXINS.add("render.SodiumEbeCommitMixin");
        SHARED_DISABLED_MIXINS.add("render.VitrailEbeMixin");
    }

    private static void disableMoreCullingGroup() {
        SHARED_DISABLED_MIXINS.add("client.SpriteContentsOpacityMixin");
        SHARED_DISABLED_MIXINS.add("map.MapRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("render.AbstractSignRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockModelFeatureRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockModelRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("render.NeoForgeBlockModelRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockModelSubmitMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockStateBaseCullingMixin");
        SHARED_DISABLED_MIXINS.add("render.EndGatewayBlockMixin");
        SHARED_DISABLED_MIXINS.add("render.EndPortalRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.ItemFrameRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.ItemQuadsCullingMixin");
        SHARED_DISABLED_MIXINS.add("render.ItemStackLayerCullingMixin");
        SHARED_DISABLED_MIXINS.add("render.LeavesBlockMixin");
        SHARED_DISABLED_MIXINS.add("render.MangroveRootsBlockMixin");
        SHARED_DISABLED_MIXINS.add("render.NeoForgeMoreBlockCullingMixin");
        SHARED_DISABLED_MIXINS.add("render.FabricModelBlockRendererCullingMixin");
        SHARED_DISABLED_MIXINS.add("render.OrderedSubmitNodeCollectorMixin");
        SHARED_DISABLED_MIXINS.add("render.PaintingRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.PaintingRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("render.PowderSnowBlockMixin");
        SHARED_DISABLED_MIXINS.add("render.ShulkerBoxRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.ShulkerBoxRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("render.SodiumBlockOcclusionMixin");
        SHARED_DISABLED_MIXINS.add("render.SubmitNodeCollectionMixin");
        SHARED_DISABLED_MIXINS.add("render.SubmitNodeStorageMixin");
        SHARED_DISABLED_MIXINS.add("weather.WeatherEffectRendererMixin");
        SHARED_DISABLED_MIXINS.add("weather.WeatherPrecipitationCullingMixin");
    }

    private static void disableGuiBatchingGroup() {
        SHARED_DISABLED_MIXINS.add("client.FontMixin");
        SHARED_DISABLED_MIXINS.add("client.GuiItemAtlasMixin");
        SHARED_DISABLED_MIXINS.add("client.GuiRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("client.GuiRenderStateNodeMixin");
        SHARED_DISABLED_MIXINS.add("client.GuiRendererBatchMixin");
        SHARED_DISABLED_MIXINS.add("client.ScissorStateMixin");
        SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererGroupMixin");
        SHARED_DISABLED_MIXINS.add("render.RenderTypeFeatureRendererStateMixin");
        SHARED_DISABLED_MIXINS.add("render.TextFeatureRendererBatchMixin");
        SHARED_DISABLED_MIXINS.add("render.TextGlyphRendererFastMixin");
    }

    private static void disableBadOptimizationsModOverlap() {
        SHARED_DISABLED_MIXINS.add("render.LightmapRenderStateExtractorMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientLevelSkyFlashAccessor");
        SHARED_DISABLED_MIXINS.add("render.EntityRenderDispatcherCacheMixin");
        SHARED_DISABLED_MIXINS.add("render.BlockEntityRenderDispatcherCacheMixin");
        SHARED_DISABLED_MIXINS.add("client.DebugRendererMixin");
        SHARED_DISABLED_MIXINS.add("client.ToastManagerMixin");
        SHARED_DISABLED_MIXINS.add("particle.ParticleEngineExtractFastMixin");
        SHARED_DISABLED_MIXINS.add("client.AbstractClientPlayerFovMixin");
        SHARED_DISABLED_MIXINS.add("client.TutorialMixin");
    }

    private static void disableBadOptimizationsGroup() {
        disableBadOptimizationsModOverlap();
        SHARED_DISABLED_MIXINS.add("render.FogRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.SkyRendererMixin");
        SHARED_DISABLED_MIXINS.add("render.EntityRendererShadowFastMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientTelemetryStubMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.EnvironmentAttributeProbeMixin");
    }

    private static void disableFastWorkbenchGroup() {
        SHARED_DISABLED_MIXINS.add("crafting.AbstractCraftingMenuMixin");
        SHARED_DISABLED_MIXINS.add("crafting.CraftingMenuCacheMixin");
        SHARED_DISABLED_MIXINS.add("crafting.ResultContainerCacheMixin");
        SHARED_DISABLED_MIXINS.add("crafting.TransientCraftingContainerBatchMixin");
        SHARED_DISABLED_MIXINS.add("crafting.ResultSlotFastMixin");
        SHARED_DISABLED_MIXINS.add("redstone.CrafterBlockFastMixin");
        SHARED_DISABLED_MIXINS.add("client.RecipeBookTickMixin");
    }

    private static void disableFastMapGroup() {
        SHARED_DISABLED_MIXINS.add("map.EntityMapCleanupMixin");
        SHARED_DISABLED_MIXINS.add("map.MapItemSavedDataAccessor");
        SHARED_DISABLED_MIXINS.add("map.MapItemSavedDataMixin");
        SHARED_DISABLED_MIXINS.add("map.MapItemUpdateMixin");
        SHARED_DISABLED_MIXINS.add("map.ServerEntityMapTrackingMixin");
        SHARED_DISABLED_MIXINS.add("map.ServerPlayerMapTrackingMixin");
        SHARED_DISABLED_MIXINS.add("map.HoldingPlayerMixin");
        SHARED_DISABLED_MIXINS.add("map.MapRendererMixin");
        SHARED_DISABLED_MIXINS.add("map.MapInstanceTextureMixin");
        SHARED_DISABLED_MIXINS.add("map.MapRenderStateMixin");
        SHARED_DISABLED_MIXINS.add("map.MapTextureManagerMixin");
        SHARED_DISABLED_MIXINS.add("map.MapGuiGraphicsMixin");
    }

    private static void disableMoonriseGroup() {
        disableC2meGroup();
        SHARED_DISABLED_MIXINS.add("chunk.PalettedContainerCountMixin");
        SHARED_DISABLED_MIXINS.add("chunk.SimpleBitStorageMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ZeroBitStorageMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackedEntityMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackingStateMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ServerLevelRandomTickMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NaturalSpawnerMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LocalMobCapFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.FlowingFluidMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.FluidStateCacheMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PerlinNoiseFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiManagerMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiSectionFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiRecordFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.AcquirePoiFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PortalForcerFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.SectionStorageColumnIndexMixin");
        SHARED_DISABLED_MIXINS.add("poi.NeoForgeSectionStorageMixin");
        SHARED_DISABLED_MIXINS.add("biome.BiomeManagerMixin");
        SHARED_DISABLED_MIXINS.add("biome.BiomeFastMixin");
    }

    private static void disableLithiumGroup() {
        SHARED_DISABLED_MIXINS.add("biome.BiomeFastMixin");
        SHARED_DISABLED_MIXINS.add("biome.BiomeManagerMixin");
        SHARED_DISABLED_MIXINS.add("biome.MobSpawnSettingsFastMixin");
        SHARED_DISABLED_MIXINS.add("block.BlockPatternFastMixin");
        SHARED_DISABLED_MIXINS.add("block.ComposterEmptyZeroAllocMixin");
        SHARED_DISABLED_MIXINS.add("block.ComposterOutputZeroAllocMixin");
        SHARED_DISABLED_MIXINS.add("block.ComposterZeroAllocMixin");
        SHARED_DISABLED_MIXINS.add("block.LeavesDecayOptimizationMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.BellBlockEntityMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.CampfireBlockEntityMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FastBeaconMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FastBeehiveMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FastBrewingStandMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FastConduitMixin");
        disableFastFurnaceMixins();
        SHARED_DISABLED_MIXINS.add("blockentity.FastHopperMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.NeoForgeFastHopperMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.FabricFastHopperMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.ShulkerBoxSleepMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkAccessHeightCacheMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackedEntityMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackingStateMixin");
        SHARED_DISABLED_MIXINS.add("chunk.CrudeIncrementalBiMapFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.HashMapPaletteFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.LevelChunkFastBlockEntityMixin");
        SHARED_DISABLED_MIXINS.add("chunk.LevelChunkTicksFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.PalettedContainerCountMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ServerChunkCacheMixin");
        SHARED_DISABLED_MIXINS.add("chunk.SimpleBitStorageMixin");
        SHARED_DISABLED_MIXINS.add("chunk.TicketStorageExpiringMixin");
        SHARED_DISABLED_MIXINS.add("chunk.NeoForgeTicketStorageAccessor");
        SHARED_DISABLED_MIXINS.add("chunk.ZeroBitStorageMixin");
        SHARED_DISABLED_MIXINS.add("core.BlockPosMixin");
        SHARED_DISABLED_MIXINS.add("core.ClassInstanceMultiMapFastMixin");
        SHARED_DISABLED_MIXINS.add("core.LevelHeightCacheMixin");
        SHARED_DISABLED_MIXINS.add("core.SortedArraySetFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.AbstractBoatFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.AgeableWaterCreatureFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.AllayClientFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.AttributeInstanceFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.AttributeMapFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.BehaviorMemoryCacheMixin");
        SHARED_DISABLED_MIXINS.add("entity.BrainFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.CopperGolemClientFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntityEquipmentFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntityFastFluidMixin");
        SHARED_DISABLED_MIXINS.add("entity.NeoEntityFastFluidMixin");
        SHARED_DISABLED_MIXINS.add("entity.NeoEntityFluidInteractionMixin");
        SHARED_DISABLED_MIXINS.add("entity.FabricEntityFluidInteractionMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntityPassengersFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntitySectionIterationMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntitySectionStorageMixin");
        SHARED_DISABLED_MIXINS.add("entity.EntitySprintParticlesMixin");
        SHARED_DISABLED_MIXINS.add("entity.FrogAttackablesSensorMixin");
        SHARED_DISABLED_MIXINS.add("entity.GateBehaviorFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.GoalFlagMixin");
        SHARED_DISABLED_MIXINS.add("entity.GoalSelectorFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.GolemRandomStrollInVillageGoalMixin");
        SHARED_DISABLED_MIXINS.add("entity.HoglinSpecificSensorMixin");
        SHARED_DISABLED_MIXINS.add("entity.InventoryFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.ItemEntityMergeMixin");
        SHARED_DISABLED_MIXINS.add("entity.LevelEntityQueryMixin");
        SHARED_DISABLED_MIXINS.add("entity.LevelPushableMixin");
        SHARED_DISABLED_MIXINS.add("entity.LivingEntityEquipmentEpochMixin");
        SHARED_DISABLED_MIXINS.add("entity.LivingEntityFastTickMixin");
        SHARED_DISABLED_MIXINS.add("entity.LlamaFollowCaravanGoalMixin");
        SHARED_DISABLED_MIXINS.add("entity.LongJumpToRandomPosFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.MemorySlotFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.MobClientAmbientFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.MoveToBlockGoalFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.NearestItemSensorMixin");
        SHARED_DISABLED_MIXINS.add("entity.ObtainRaidLeaderBannerGoalMixin");
        SHARED_DISABLED_MIXINS.add("entity.OldMinecartBehaviorFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.PiglinSpecificSensorMixin");
        SHARED_DISABLED_MIXINS.add("entity.RaidFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.RaiderBannerCacheMixin");
        SHARED_DISABLED_MIXINS.add("entity.RemoveBlockGoalFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.SensorFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.ServerEntityFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.TemptingSensorMixin");
        SHARED_DISABLED_MIXINS.add("entity.VillagerGoalPackagesFastMixin");
        SHARED_DISABLED_MIXINS.add("entity.WrappedGoalMixin");
        SHARED_DISABLED_MIXINS.add("entity.villager.SecondaryPoiSensorOptimizationMixin");
        SHARED_DISABLED_MIXINS.add("explosion.EntityBasedExplosionDamageCalculatorMixin");
        SHARED_DISABLED_MIXINS.add("explosion.ServerExplosionMixin");
        SHARED_DISABLED_MIXINS.add("explosion.NeoForgeServerExplosionMixin");
        SHARED_DISABLED_MIXINS.add("explosion.FabricServerExplosionMixin");
        SHARED_DISABLED_MIXINS.add("map.EntityMapCleanupMixin");
        SHARED_DISABLED_MIXINS.add("map.HoldingPlayerMixin");
        SHARED_DISABLED_MIXINS.add("map.MapItemSavedDataAccessor");
        SHARED_DISABLED_MIXINS.add("map.MapItemSavedDataMixin");
        SHARED_DISABLED_MIXINS.add("map.ServerEntityMapTrackingMixin");
        SHARED_DISABLED_MIXINS.add("map.ServerPlayerMapTrackingMixin");
        SHARED_DISABLED_MIXINS.add("math.AABBMixin");
        SHARED_DISABLED_MIXINS.add("math.AxisCycleFastMixin");
        SHARED_DISABLED_MIXINS.add("math.DirectionFastMixin");
        SHARED_DISABLED_MIXINS.add("math.MthMixin");
        SHARED_DISABLED_MIXINS.add("math.Vec3Mixin");
        SHARED_DISABLED_MIXINS.add("memory.EntityTickListLeakMixin");
        SHARED_DISABLED_MIXINS.add("memory.PalettedContainerThreadingMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.BinaryHeapFastMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.BlockStateBasePathTypeMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.HappyGhastNavigationMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.LivingEntityNavigationMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.MobNavigationTrackMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.NodeEvaluatorAccessor");
        SHARED_DISABLED_MIXINS.add("pathfinding.PathFinderMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.PathNavigationMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.PathNavigationRegionFastMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.ServerEntityCallbacksNavigationMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.ServerLevelNavigationMixin");
        SHARED_DISABLED_MIXINS.add("pathfinding.WalkNodeEvaluatorFastMixin");
        SHARED_DISABLED_MIXINS.add("physics.BlockCollisionsMixin");
        SHARED_DISABLED_MIXINS.add("physics.BlockFullShapeCacheMixin");
        SHARED_DISABLED_MIXINS.add("physics.BlockGetterRaycastMixin");
        SHARED_DISABLED_MIXINS.add("physics.CollisionGetterFreePosMixin");
        SHARED_DISABLED_MIXINS.add("physics.CubePointRangeMixin");
        SHARED_DISABLED_MIXINS.add("physics.CubeVoxelShapeMixin");
        SHARED_DISABLED_MIXINS.add("physics.EntityCollideMixin");
        SHARED_DISABLED_MIXINS.add("physics.EntityCollisionContextMixin");
        SHARED_DISABLED_MIXINS.add("physics.LevelCollisionFastMixin");
        SHARED_DISABLED_MIXINS.add("physics.ShapesCollideMixin");
        SHARED_DISABLED_MIXINS.add("physics.StepBasedCollectorFastMixin");
        SHARED_DISABLED_MIXINS.add("physics.VoxelShapeCacheMixin");
        SHARED_DISABLED_MIXINS.add("physics.WorldBorderFastMixin");
        SHARED_DISABLED_MIXINS.add("piston.PistonBaseBlockMixin");
        SHARED_DISABLED_MIXINS.add("piston.PistonMovingBlockEntityMixin");
        SHARED_DISABLED_MIXINS.add("piston.PistonStructureResolverMixin");
        SHARED_DISABLED_MIXINS.add("piston.ServerLevelBlockEventsMixin");
        SHARED_DISABLED_MIXINS.add("poi.AcquirePoiFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiManagerMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiRecordFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PoiSectionFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.PortalForcerFastMixin");
        SHARED_DISABLED_MIXINS.add("poi.SectionStorageAccessor");
        SHARED_DISABLED_MIXINS.add("poi.SectionStorageColumnIndexMixin");
        SHARED_DISABLED_MIXINS.add("poi.NeoForgeSectionStorageMixin");
        SHARED_DISABLED_MIXINS.add("projectile.ProjectileUtilFastMixin");
        SHARED_DISABLED_MIXINS.add("redstone.ComparatorBlockOptimizationMixin");
        SHARED_DISABLED_MIXINS.add("redstone.RedstoneWireBlockFastMixin");
        SHARED_DISABLED_MIXINS.add("redstone.RedstoneWireEvaluatorFastMixin");
        SHARED_DISABLED_MIXINS.add("sculk.EuclideanGameEventListenerRegistryMixin");
        SHARED_DISABLED_MIXINS.add("sculk.GameEventDispatcherMixin");
        SHARED_DISABLED_MIXINS.add("sculk.LevelChunkListenerMixin");
        SHARED_DISABLED_MIXINS.add("sculk.ServerLevelGameEventMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.AquiferNoiseBasedMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.BlockStatePairKeyHashMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.FlowingFluidMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.FluidStateCacheMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.HeightmapMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LevelChunkSectionMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NaturalSpawnerMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NoiseBasedChunkGeneratorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PalettedContainerNoisiumMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ServerLevelRandomTickMixin");
    }

    private static void disableC2meGroup() {
        SHARED_DISABLED_MIXINS.add("chunk.ChunkAccessHeightCacheMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkAccessReferencesMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkHolderAccessMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkHolderStatusGuardMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapAutosaveOptimizerMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkStatusTasksDeadlockMixin");
        SHARED_DISABLED_MIXINS.add("chunk.CrudeIncrementalBiMapFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.HashMapPaletteFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.LevelChunkTicksFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ProtoChunkFastBlockMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ServerChunkCacheMixin");
        SHARED_DISABLED_MIXINS.add("chunk.TicketStorageExpiringMixin");
        SHARED_DISABLED_MIXINS.add("chunk.NeoForgeTicketStorageAccessor");
        SHARED_DISABLED_MIXINS.add("core.CompoundTag1FastMixin");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagFastMixin");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagAccessor");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagNeoForgeMixin");
        SHARED_DISABLED_MIXINS.add("core.IdentifierCacheMixin");
        SHARED_DISABLED_MIXINS.add("core.ListTagFastMixin");
        SHARED_DISABLED_MIXINS.add("core.SortedArraySetFastMixin");
        SHARED_DISABLED_MIXINS.add("lighting.ThreadedLevelLightEngineMixin");
        SHARED_DISABLED_MIXINS.add("memory.PalettedContainerThreadingMixin");
        SHARED_DISABLED_MIXINS.add("threading.UtilWorkerPriorityMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.AquiferNoiseBasedMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.BeardifierMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ChunkGeneratorStructureStateMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ChunkGeneratorStructureSyncMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ClimateRTreeFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ClimateRTreeNodeMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ConcentricRingsPlacementMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.HeightmapMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.InterpolatedSamplerFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.JigsawPlacementMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.JigsawPlacementPlacerMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.JigsawReplacementProcessorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LegacyRandomWorldgenMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LevelChunkSectionMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LocalMobCapCalculatorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MaterialRuleContextMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MaterialSystemBufferMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MinecraftServerSpawnMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NoiseBasedChunkGeneratorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PalettedContainerNoisiumMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.SequenceRuleFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.SinglePoolElementMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.StaticCache2DMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.StructurePiecesBuilderMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.UnsyncedRandomInitMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.WorldGenRegionMixin");
    }

    private static void disableNoisiumGroup() {
        SHARED_DISABLED_MIXINS.add("biome.BiomeFastMixin");
        SHARED_DISABLED_MIXINS.add("biome.BiomeManagerMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ProtoChunkFastBlockMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.AquiferNoiseBasedMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.BeardifierMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.CombiningPredicateMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.DebugLevelSourceFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NeoForgeDebugLevelSourceMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.HeightmapMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.InterpolatedSamplerFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LegacyRandomWorldgenMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LevelChunkSectionMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MaterialRuleContextMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MaterialSystemBufferMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NoiseBasedChunkGeneratorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.OreFeatureMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PalettedContainerNoisiumMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PerlinNoiseFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.SequenceRuleFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.SimplexNoiseFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.SmearedPerlinNoiseFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.StateTestingPredicateMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.UnsyncedRandomInitMixin");
    }

    private static void disableServerCoreGroup() {
        SHARED_DISABLED_MIXINS.add("block.LiquidBlockRandomTickMixin");
        SHARED_DISABLED_MIXINS.add("blockentity.BaseCommandBlockFastMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapAutosaveOptimizerMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackedEntityMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ChunkMapTrackingStateMixin");
        SHARED_DISABLED_MIXINS.add("entity.ArmorStandOptimizationMixin");
        SHARED_DISABLED_MIXINS.add("entity.BeeSyncLoadMixin");
        SHARED_DISABLED_MIXINS.add("entity.LivingEntityArmorStandTickMixin");
        SHARED_DISABLED_MIXINS.add("entity.MobAiThrottlerMixin");
        SHARED_DISABLED_MIXINS.add("entity.MobDespawnFastPathMixin");
        SHARED_DISABLED_MIXINS.add("entity.RemoveBlockGoalSyncMixin");
        SHARED_DISABLED_MIXINS.add("entity.villager.SleepInBedSyncMixin");
        SHARED_DISABLED_MIXINS.add("entity.villager.VillagerLobotomyMixin");
        SHARED_DISABLED_MIXINS.add("redstone.LevelComparatorSyncLoadMixin");
        SHARED_DISABLED_MIXINS.add("sculk.DynamicGameEventListenerSyncMixin");
        SHARED_DISABLED_MIXINS.add("weather.LevelChunkLightningMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ChunkGeneratorStructureSyncMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LocalMobCapCalculatorMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.LocalMobCapFastMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NaturalSpawnerMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.PatrolSpawnerFastMixin");
    }

    private static void disableFerriteCoreGroup() {
        SHARED_DISABLED_MIXINS.add("chunk.PalettedContainerCountMixin");
        SHARED_DISABLED_MIXINS.add("client.QuadCollectionBuilderDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("core.CompoundTag1FastMixin");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagFastMixin");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagAccessor");
        SHARED_DISABLED_MIXINS.add("core.CompoundTagNeoForgeMixin");
        SHARED_DISABLED_MIXINS.add("core.IdentifierCacheMixin");
        SHARED_DISABLED_MIXINS.add("core.ListTagFastMixin");
        SHARED_DISABLED_MIXINS.add("core.PatchedDataComponentMapMixin");
        SHARED_DISABLED_MIXINS.add("memory.ArrayVoxelShapeAccessor");
        SHARED_DISABLED_MIXINS.add("memory.BitSetDiscreteVoxelShapeAccessor");
        SHARED_DISABLED_MIXINS.add("memory.BlockBehaviourCacheDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("memory.BlockCapabilityAccessor");
        SHARED_DISABLED_MIXINS.add("memory.BlockStateCacheDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("memory.CapabilityHooksCompactMixin");
        SHARED_DISABLED_MIXINS.add("memory.EntityCapabilityAccessor");
        SHARED_DISABLED_MIXINS.add("memory.ItemCapabilityAccessor");
        SHARED_DISABLED_MIXINS.add("memory.MappedRegistryCompactMixin");
        SHARED_DISABLED_MIXINS.add("memory.PalettedContainerThreadingMixin");
        SHARED_DISABLED_MIXINS.add("memory.PropertyInternMixin");
        SHARED_DISABLED_MIXINS.add("memory.RegisterCapabilitiesEventTrackMixin");
        SHARED_DISABLED_MIXINS.add("memory.SliceShapeAccessor");
        SHARED_DISABLED_MIXINS.add("memory.StateDefinitionRadixMixin");
        SHARED_DISABLED_MIXINS.add("memory.StateHolderKeysAccessor");
        SHARED_DISABLED_MIXINS.add("memory.StateHolderRadixMixin");
        SHARED_DISABLED_MIXINS.add("memory.SubShapeAccessor");
        SHARED_DISABLED_MIXINS.add("memory.VoxelShapeMemoryAccessor");
        SHARED_DISABLED_MIXINS.add("memory.WallBlockShapeDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("startup.TagEntryCacheMixin");
        SHARED_DISABLED_MIXINS.add("startup.TagOrElementLocationCacheMixin");
    }

    private static void disableModernFixGroup() {
        SHARED_DISABLED_MIXINS.add("chunk.ChunkStatusTasksDeadlockMixin");
        SHARED_DISABLED_MIXINS.add("chunk.ImposterProtoChunkCompactMixin");
        SHARED_DISABLED_MIXINS.add("chunk.PalettedContainerCompactReadMixin");
        SHARED_DISABLED_MIXINS.add("client.BlockColorsSafetyMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientChunkCacheLeakMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientChunkStorageLeakMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientConfigurationPacketListenerMixin");
        SHARED_DISABLED_MIXINS.add("client.ClientLevelLeakMixin");
        SHARED_DISABLED_MIXINS.add("client.IntegratedServerPriorityMixin");
        SHARED_DISABLED_MIXINS.add("client.LevelLeakAccessor");
        SHARED_DISABLED_MIXINS.add("client.LivingEntityRendererLayerSafetyMixin");
        SHARED_DISABLED_MIXINS.add("client.MemoryLeakFixMixin");
        SHARED_DISABLED_MIXINS.add("client.ModelManagerMemoryMixin");
        SHARED_DISABLED_MIXINS.add("client.NeoForgeModelManagerMemoryMixin");
        SHARED_DISABLED_MIXINS.add("client.PoseStackAccessor");
        SHARED_DISABLED_MIXINS.add("client.QuadCollectionBuilderDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("client.ReloadableResourceManagerSafetyMixin");
        SHARED_DISABLED_MIXINS.add("client.SessionSearchTreesMixin");
        SHARED_DISABLED_MIXINS.add("client.NeoForgeSessionSearchTreesMixin");
        SHARED_DISABLED_MIXINS.add("client.UnihexProviderFastMixin");
        SHARED_DISABLED_MIXINS.add("core.IdentifierCacheMixin");
        SHARED_DISABLED_MIXINS.add("core.ReloadableServerResourcesMixin");
        SHARED_DISABLED_MIXINS.add("crafting.RecipeManagerFastMixin");
        SHARED_DISABLED_MIXINS.add("crafting.RecipeMapMixin");
        SHARED_DISABLED_MIXINS.add("crafting.NeoForgeRecipeMapMixin");
        SHARED_DISABLED_MIXINS.add("memory.EntityTickListLeakMixin");
        SHARED_DISABLED_MIXINS.add("memory.MappedRegistryCompactMixin");
        SHARED_DISABLED_MIXINS.add("memory.PropertyInternMixin");
        SHARED_DISABLED_MIXINS.add("memory.WallBlockShapeDeduplicationMixin");
        SHARED_DISABLED_MIXINS.add("render.PoseStackGuardMixin");
        SHARED_DISABLED_MIXINS.add("startup.BaseMapCodecMixin");
        SHARED_DISABLED_MIXINS.add("startup.CreativeModeTabMemoMixin");
        SHARED_DISABLED_MIXINS.add("startup.DataFixTypesMixin");
        SHARED_DISABLED_MIXINS.add("startup.DataFixerUpperMixin");
        SHARED_DISABLED_MIXINS.add("startup.DataFixersMixin");
        SHARED_DISABLED_MIXINS.add("startup.FilePackResourcesMixin");
        SHARED_DISABLED_MIXINS.add("startup.MinecraftServerReloadExecutorMixin");
        SHARED_DISABLED_MIXINS.add("startup.PathPackResourcesMixin");
        SHARED_DISABLED_MIXINS.add("startup.SharedZipFileAccessAccessor");
        SHARED_DISABLED_MIXINS.add("startup.StrictUnboundedMapCodecMixin");
        SHARED_DISABLED_MIXINS.add("startup.TagEntryCacheMixin");
        SHARED_DISABLED_MIXINS.add("startup.TagOrElementLocationCacheMixin");
        SHARED_DISABLED_MIXINS.add("startup.VanillaRegistriesMemoMixin");
        SHARED_DISABLED_MIXINS.add("threading.UtilWorkerPriorityMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ChunkGeneratorStructureStateMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.ConcentricRingsPlacementMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.MinecraftServerSpawnMixin");
        SHARED_DISABLED_MIXINS.add("worldgen.NoiseBasedChunkGeneratorMixin");
    }

    private static void disableKryptonGroup() {
        SHARED_DISABLED_MIXINS.add("entity.ServerEntityFastMixin");
        SHARED_DISABLED_MIXINS.add("network.ChunkMapFlushMixin");
        SHARED_DISABLED_MIXINS.add("network.ServerCommonPacketListenerAccessor");
        SHARED_DISABLED_MIXINS.add("network.CipherBaseAccessor");
        SHARED_DISABLED_MIXINS.add("network.CipherDecoderMixin");
        SHARED_DISABLED_MIXINS.add("network.CipherEncoderMixin");
        SHARED_DISABLED_MIXINS.add("network.CompressionDecoderMixin");
        SHARED_DISABLED_MIXINS.add("network.CompressionEncoderMixin");
        SHARED_DISABLED_MIXINS.add("network.ConnectionFlushConsolidationMixin");
        SHARED_DISABLED_MIXINS.add("network.LegacyQueryHandlerMixin");
        SHARED_DISABLED_MIXINS.add("network.PacketProcessorMixin");
        SHARED_DISABLED_MIXINS.add("network.PlayerChunkSenderFlushMixin");
        SHARED_DISABLED_MIXINS.add("network.ServerChunkCacheFlushMixin");
        SHARED_DISABLED_MIXINS.add("network.ServerStatusPacketListenerImplMixin");
        SHARED_DISABLED_MIXINS.add("network.SynchedEntityDataMixin");
        SHARED_DISABLED_MIXINS.add("network.Utf8StringMixin");
        SHARED_DISABLED_MIXINS.add("network.VarIntMixin");
        SHARED_DISABLED_MIXINS.add("network.VarLongMixin");
        SHARED_DISABLED_MIXINS.add("network.Varint21FrameDecoderMixin");
        SHARED_DISABLED_MIXINS.add("network.Varint21LengthFieldPrependerMixin");
    }

    private static boolean hasCustomBlockRenderer() {
        try {
            return GluonPlatform.INSTANCE.hasCustomBlockRenderer();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasAny(String... modIds) {
        for (String id : modIds) {
            try {
                if (GluonPlatform.INSTANCE.isModLoaded(id)) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!this.mixinPrefix.isEmpty() && !mixinClassName.startsWith(this.mixinPrefix)) {
            return false;
        }
        String rel = !this.mixinPrefix.isEmpty()
                ? mixinClassName.substring(this.mixinPrefix.length())
                : mixinClassName;
        boolean apply = !(sharedDisableLightingPackage && rel.startsWith("lighting."))
                && !SHARED_DISABLED_MIXINS.contains(rel);
        return recordMixinDecision(mixinClassName, apply);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
