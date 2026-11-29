package net.ashpapi.gluon.mixin.render;

import java.util.function.Function;
import net.ashpapi.gluon.access.GluonSignTextCache;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SignText.class, priority = 1500)
public abstract class SignTextEmptyCacheMixin implements GluonSignTextCache {

    @Unique
    private byte gluon$visibleCacheMask;

    @Unique
    private @Nullable Object gluon$clientRenderCache;

    @Inject(
        method = "getRenderMessages",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/level/block/entity/SignText;renderMessages:[Lnet/minecraft/util/FormattedCharSequence;",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void gluon$invalidatePreparedCacheOnRebuild(
            boolean filtered,
            Function<Component, FormattedCharSequence> splitter,
            CallbackInfoReturnable<FormattedCharSequence[]> cir
    ) {
        this.gluon$clientRenderCache = null;
    }

    @Override
    public boolean gluon$hasVisibleMessage(boolean filtered) {
        int readyBit = filtered ? 4 : 1;
        int valBit = filtered ? 8 : 2;
        byte mask = this.gluon$visibleCacheMask;
        if ((mask & readyBit) != 0) {
            return (mask & valBit) != 0;
        }
        boolean nonEmpty = GluonSignTextCache.gluon$computeVisibleMessage((SignText) (Object) this, filtered);
        byte updated = (byte) (mask | readyBit | (nonEmpty ? valBit : 0));
        this.gluon$visibleCacheMask = updated;
        return nonEmpty;
    }

    @Override
    public @Nullable Object gluon$getClientRenderCache() {
        return this.gluon$clientRenderCache;
    }

    @Override
    public void gluon$setClientRenderCache(@Nullable Object cache) {
        this.gluon$clientRenderCache = cache;
    }
}
