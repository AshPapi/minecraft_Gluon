package net.ashpapi.gluon.mixin.startup;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Collection;
import java.util.Set;
import net.ashpapi.gluon.core.GluonTagEpoch;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = CreativeModeTab.class, priority = 1500)
public abstract class CreativeModeTabMemoMixin {

    @Unique
    private static long gluon$categoryBuildGeneration;

    @Shadow
    @Final
    private CreativeModeTab.Type type;

    @Shadow
    private Collection<ItemStack> displayItems;

    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Unique
    private CreativeModeTab.@Nullable ItemDisplayParameters gluon$lastParams;

    @Unique
    private int gluon$lastTagEpoch = -1;

    @Unique
    private long gluon$lastCategoryGen = -1L;

    @WrapMethod(method = "buildContents")
    private void gluon$memoizeBuildContents(
            CreativeModeTab.ItemDisplayParameters parameters,
            Operation<Void> original
    ) {
        synchronized (CreativeModeTab.class) {
            int tagEpoch = GluonTagEpoch.current();
            if (this.type == CreativeModeTab.Type.CATEGORY) {
                if (this.gluon$lastParams != null
                        && this.gluon$lastTagEpoch == tagEpoch
                        && !this.displayItems.isEmpty()
                        && this.gluon$lastParams.equals(parameters)) {
                    return;
                }
                original.call(parameters);
                this.gluon$lastParams = parameters;
                this.gluon$lastTagEpoch = tagEpoch;
                gluon$categoryBuildGeneration++;
                this.gluon$lastCategoryGen = gluon$categoryBuildGeneration;
            } else {
                if (this.gluon$lastParams != null
                        && this.gluon$lastTagEpoch == tagEpoch
                        && this.gluon$lastCategoryGen == gluon$categoryBuildGeneration
                        && (!this.displayItems.isEmpty() || !this.displayItemsSearchTab.isEmpty())
                        && this.gluon$lastParams.equals(parameters)) {
                    return;
                }
                original.call(parameters);
                this.gluon$lastParams = parameters;
                this.gluon$lastTagEpoch = tagEpoch;
                this.gluon$lastCategoryGen = gluon$categoryBuildGeneration;
            }
        }
    }
}
