package net.ashpapi.gluon.fabric.mixin;

import java.util.List;
import java.util.Set;
import net.ashpapi.gluon.mixin.GluonMixinPlugin;
import net.ashpapi.gluon.platform.GluonPlatform;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class FabricMixinPlugin implements IMixinConfigPlugin {

    private final GluonMixinPlugin delegate = new GluonMixinPlugin();
    private String mixinPrefix = "";

    private boolean hasSodium;
    private boolean hasLithium;
    private boolean hasIris;
    private boolean hasCustomFrapiRenderer;

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPrefix = (mixinPackage != null && !mixinPackage.isEmpty()) ? mixinPackage + "." : "";
        this.delegate.onLoad(mixinPackage);

        FabricLoader loader = FabricLoader.getInstance();
        this.hasSodium = loader.isModLoaded("sodium") || loader.isModLoaded("embeddium") || loader.isModLoaded("rubidium");
        this.hasLithium = loader.isModLoaded("lithium") || loader.isModLoaded("radium") || loader.isModLoaded("canary");
        this.hasIris = loader.isModLoaded("iris") || loader.isModLoaded("oculus");
        this.hasCustomFrapiRenderer = GluonPlatform.INSTANCE.hasCustomBlockRenderer();
    }

    @Override
    public String getRefMapperConfig() {
        return this.delegate.getRefMapperConfig();
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!this.mixinPrefix.isEmpty() && !mixinClassName.startsWith(this.mixinPrefix)) {
            return false;
        }
        if (!this.delegate.shouldApplyMixin(targetClassName, mixinClassName)) {
            return false;
        }
        String rel = !this.mixinPrefix.isEmpty()
                ? mixinClassName.substring(this.mixinPrefix.length())
                : mixinClassName;

        if ("render.SectionCompilerEbeMixin".equals(rel)) {
            if (this.hasSodium || this.hasIris || this.hasCustomFrapiRenderer) {
                if (this.hasCustomFrapiRenderer && !this.hasSodium && !this.hasIris) {
                    GluonMixinPlugin.addDisableReason("mod:frapi_renderer");
                }
                return GluonMixinPlugin.recordMixinDecision(mixinClassName, false);
            }
        }

        if ("blockentity.FabricFastHopperMixin".equals(rel)
                || "blockentity.FabricFastFurnaceSleepMixin".equals(rel)
                || "entity.FabricEntityFluidInteractionMixin".equals(rel)
                || "explosion.FabricServerExplosionMixin".equals(rel)) {
            if (this.hasLithium) {
                return GluonMixinPlugin.recordMixinDecision(mixinClassName, false);
            }
        }

        return GluonMixinPlugin.recordMixinDecision(mixinClassName, true);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        this.delegate.acceptTargets(myTargets, otherTargets);
    }

    @Override
    public List<String> getMixins() {
        return this.delegate.getMixins();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        this.delegate.preApply(targetClassName, targetClass, mixinClassName, mixinInfo);
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        this.delegate.postApply(targetClassName, targetClass, mixinClassName, mixinInfo);
    }
}
