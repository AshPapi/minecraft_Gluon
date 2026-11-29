package net.ashpapi.gluon.core;

import com.google.common.cache.LoadingCache;
import net.ashpapi.gluon.mixin.core.DataComponentsAccessor;
import net.ashpapi.gluon.mixin.core.EncoderCacheAccessor;
import net.minecraft.util.EncoderCache;

public final class GluonEncoderCacheCleaner {

    private GluonEncoderCacheCleaner() {
    }

    public static void clear() {
        try {
            EncoderCache encoderCache = DataComponentsAccessor.gluon$getEncoderCache();
            if (encoderCache instanceof EncoderCacheAccessor accessor) {
                LoadingCache<?, ?> cache = accessor.gluon$getCache();
                if (cache != null) {
                    cache.invalidateAll();
                    cache.cleanUp();
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
